package sa.com.mcp.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login request payload.")
public record AuthenticationModel(

    @Schema(
        description = "The unique identifier of the user, e.g. 'u100', 'u300'.",
        example = "u100",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String userId,

    @Schema(
        description = "The user's password. Any non-empty value is accepted in this POC.",
        example = "pass",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String password
) {}
