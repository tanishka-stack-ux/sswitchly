package live.switchly.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 8, message = "must be at least 8 characters")
        String password,

        @NotBlank
        String name,

        @NotBlank
        String organizationName
) {}