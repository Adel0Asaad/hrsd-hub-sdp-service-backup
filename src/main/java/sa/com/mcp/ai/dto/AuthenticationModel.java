package sa.com.mcp.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login request payload for HRSD authentication.")
public record AuthenticationModel(

    @Schema(
        description = "The username for HRSD authentication.",
        example = "ah.ibrahim",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String username,

    @Schema(
        description = "The user's password for HRSD authentication.",
        example = "password",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String password
) {}
