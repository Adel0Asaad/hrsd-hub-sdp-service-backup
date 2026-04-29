package sa.com.mcp.ai.dto;

import java.time.Instant;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successfully creating a vacation request.")
public record VacationResponse(

    @Schema(description = "The unique identifier of the vacation request (UUID).",
            example = "f1e2d3c4-b5a6-7890-1234-567890abcdef")
    String id,

    @Schema(description = "The employee's unique identifier.",
            example = "u100")
    String userId,

    @Schema(description = "The first day of the vacation period (yyyy-MM-dd).",
            example = "2026-05-01", type = "string", format = "date")
    LocalDate startDate,

    @Schema(description = "The last day of the vacation period (yyyy-MM-dd).",
            example = "2026-05-15", type = "string", format = "date")
    LocalDate endDate,

    @Schema(description = "The unique identifier of the delegate covering during the vacation.",
            example = "u200")
    String delegateUserId,

    @Schema(description = "The full name of the delegate.",
            example = "Sara Noor")
    String delegateName,

    @Schema(description = "Current status of the vacation request.",
            example = "SUBMITTED",
            allowableValues = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELLED"})
    String status,

    @Schema(description = "The ISO-8601 timestamp when the request was created.",
            example = "2026-04-16T12:00:00Z")
    Instant createdAt
) {}
