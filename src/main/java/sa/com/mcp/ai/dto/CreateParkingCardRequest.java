package sa.com.mcp.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to issue a new disabled parking card for a beneficiary.")
public record CreateParkingCardRequest(

    @Schema(
        description = "The unique identifier of the beneficiary requesting the parking card. "
            + "Must match an existing user with disabled=true.",
        example = "u100",
        minLength = 1,
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String userId,

    @Schema(
        description = "The full legal name of the beneficiary as it should appear on the parking card.",
        example = "Ahmad Ali",
        minLength = 1,
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String userName
) {}
