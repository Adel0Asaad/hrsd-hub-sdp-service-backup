package sa.com.mcp.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Information about the person who will act as delegate during the vacation period.")
public record DelegateInfo(

    @Schema(
        description = "The unique identifier of the delegate employee.",
        example = "u200",
        minLength = 1,
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String userId,

    @Schema(
        description = "The full name of the delegate employee.",
        example = "Sara Noor",
        minLength = 1,
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String name
) {}
