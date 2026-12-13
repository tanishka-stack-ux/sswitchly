package live.switchly.api.dto;

import live.switchly.api.model.Role;

import java.util.UUID;

public record MemberResponse(
        UUID userId,
        String email,
        String name,
        UUID organizationId,
        Role role
) {}