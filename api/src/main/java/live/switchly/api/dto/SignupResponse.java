package live.switchly.api.dto;

import java.util.UUID;

public record SignupResponse(
        UUID userId,
        String email,
        String name,
        UUID organizationId,
        String organizationName,
        UUID projectId,
        String accessToken
) {}