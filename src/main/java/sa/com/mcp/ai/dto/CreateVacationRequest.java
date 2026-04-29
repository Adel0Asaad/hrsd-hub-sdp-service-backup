package sa.com.mcp.ai.dto;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to create a new vacation request with start/end dates and a delegate.")
public record CreateVacationRequest(

    @Schema(
        description = "The unique identifier of the employee requesting the vacation.",
        example = "u100",
        minLength = 1,
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank
    String userId,

    @Schema(
        description = "The first day of the vacation period in ISO format (yyyy-MM-dd). Must be today or a future date.",
        example = "2026-05-01",
        type = "string",
        format = "date",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull
    LocalDate startDate,

    @Schema(
        description = "The last day of the vacation period in ISO format (yyyy-MM-dd). Must be on or after startDate.",
        example = "2026-05-15",
        type = "string",
        format = "date",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull
    LocalDate endDate,

    @Schema(
        description = "The delegate who will cover responsibilities during the vacation. "
            + "Must include the delegate's userId and full name.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Valid
    @NotNull
    DelegateInfo delegate
) {}
