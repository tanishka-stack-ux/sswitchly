package live.switchly.api.service;

import live.switchly.api.exception.ForbiddenException;
import live.switchly.api.exception.NotFoundException;
import live.switchly.api.exception.UnauthorizedException;
import live.switchly.api.model.Flag;
import live.switchly.api.model.Membership;
import live.switchly.api.model.Project;
import live.switchly.api.model.Role;
import live.switchly.api.model.User;
import live.switchly.api.repository.FlagRepository;
import live.switchly.api.repository.MembershipRepository;
import live.switchly.api.repository.ProjectRepository;
import live.switchly.api.repository.UserRepository;
import live.switchly.api.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.UUID;

// Answers one question before every request touches data: "may the current user do this?"
// Not a member of the organization → 404, exactly as if it didn't exist.
// A member, but not allowed to do this → 403.
@Service
public class AccessService {

    private final CurrentUser currentUser;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final ProjectRepository projectRepository;
    private final FlagRepository flagRepository;

    public AccessService(CurrentUser currentUser,
                         UserRepository userRepository,
                         MembershipRepository membershipRepository,
                         ProjectRepository projectRepository,
                         FlagRepository flagRepository) {
        this.currentUser = currentUser;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.projectRepository = projectRepository;
        this.flagRepository = flagRepository;
    }

    public void checkOrganization(UUID organizationId) {
        if (!isMember(organizationId)) {
            throw new NotFoundException("Organization " + organizationId + " not found");
        }
    }

    public void checkOrganizationAdmin(UUID organizationId) {
        Membership membership = membershipRepository.findByUserIdAndOrganizationId(currentUser.id(), organizationId)
                .orElseThrow(() -> new NotFoundException("Organization " + organizationId + " not found"));
        if (membership.getRole() != Role.TENANT_ADMIN) {
            throw new ForbiddenException("Only an admin of this organization can do this");
        }
    }

    public void checkProject(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " not found"));
        if (!isMember(project.getOrganizationId())) {
            throw new NotFoundException("Project " + projectId + " not found");
        }
    }

    public void checkFlag(UUID flagId) {
        Flag flag = flagRepository.findById(flagId)
                .orElseThrow(() -> new NotFoundException("Flag " + flagId + " not found"));
        if (!isMember(flag.getOrganizationId())) {
            throw new NotFoundException("Flag " + flagId + " not found");
        }
    }

    public void checkPlatformOwner() {
        User user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new UnauthorizedException("This account no longer exists"));
        if (!user.isPlatformOwner()) {
            throw new ForbiddenException("Only the Switchly team can do this");
        }
    }

    private boolean isMember(UUID organizationId) {
        return membershipRepository.existsByUserIdAndOrganizationId(currentUser.id(), organizationId);
    }
}