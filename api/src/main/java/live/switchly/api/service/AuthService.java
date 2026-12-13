package live.switchly.api.service;

import live.switchly.api.dto.LoginRequest;
import live.switchly.api.dto.LoginResponse;
import live.switchly.api.dto.MeResponse;
import live.switchly.api.dto.SignupRequest;
import live.switchly.api.dto.SignupResponse;
import live.switchly.api.exception.ConflictException;
import live.switchly.api.exception.UnauthorizedException;
import live.switchly.api.model.Membership;
import live.switchly.api.model.Organization;
import live.switchly.api.model.Project;
import live.switchly.api.model.Role;
import live.switchly.api.model.User;
import live.switchly.api.repository.MembershipRepository;
import live.switchly.api.repository.UserRepository;
import live.switchly.api.security.CurrentUser;
import live.switchly.api.security.TokenService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import live.switchly.api.dto.AddMemberRequest;
import live.switchly.api.dto.MemberResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final OrganizationService organizationService;
    private final ProjectService projectService;
    private final TokenService tokenService;
    private final CurrentUser currentUser;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository,
                       MembershipRepository membershipRepository,
                       OrganizationService organizationService,
                       ProjectService projectService,
                       TokenService tokenService,
                       CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.organizationService = organizationService;
        this.projectService = projectService;
        this.tokenService = tokenService;
        this.currentUser = currentUser;
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with email '" + email + "' already exists");
        }

        // 1. The user. We store a hash of the password, never the password itself.
        String passwordHash = passwordEncoder.encode(request.password());
        User user = userRepository.save(new User(UUID.randomUUID(), email, passwordHash, request.name()));

        // 2. Their organization.
        Organization organization = organizationService.create(request.organizationName());

        // 3. The link between them: this user is an admin of this organization.
        membershipRepository.save(new Membership(UUID.randomUUID(), user.getId(), organization.getId(), Role.TENANT_ADMIN));

        // 4. A first project, which also creates dev, staging and prod.
        Project project = projectService.create(organization.getId(), "Default Project");

        // 5. A token, so they're logged in straight away.
        String accessToken = tokenService.createToken(user);

        return new SignupResponse(user.getId(), user.getEmail(), user.getName(),
                organization.getId(), organization.getName(), project.getId(), accessToken);
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Same answer for "no such email" and "wrong password", so nobody can find out which emails have accounts.
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return new LoginResponse(tokenService.createToken(user), "Bearer", tokenService.getExpirySeconds());
    }

    public MeResponse me() {
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new UnauthorizedException("This account no longer exists"));

        List<MeResponse.MembershipInfo> memberships = new ArrayList<>();
        for (Membership membership : membershipRepository.findByUserId(user.getId())) {
            Organization organization = organizationService.findById(membership.getOrganizationId());
            memberships.add(new MeResponse.MembershipInfo(organization.getId(), organization.getName(), membership.getRole()));
        }
        return new MeResponse(user.getId(), user.getEmail(), user.getName(), user.isPlatformOwner(), memberships);
    }
    @Transactional
    public MemberResponse addMember(UUID organizationId, AddMemberRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with email '" + email + "' already exists");
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User user = userRepository.save(new User(UUID.randomUUID(), email, passwordHash, request.name()));
        membershipRepository.save(new Membership(UUID.randomUUID(), user.getId(), organizationId, request.role()));

        return new MemberResponse(user.getId(), user.getEmail(), user.getName(), organizationId, request.role());
    }
}