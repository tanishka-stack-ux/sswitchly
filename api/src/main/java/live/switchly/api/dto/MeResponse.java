package live.switchly.api.dto;

import live.switchly.api.model.Role;

import java.util.List;
import java.util.UUID;

public record MeResponse(
        UUID userId,
        String email,
        String name,
        boolean platformOwner,
        List<MembershipInfo> memberships
) {

    public record MembershipInfo(UUID organizationId, String organizationName, Role role) {}
}