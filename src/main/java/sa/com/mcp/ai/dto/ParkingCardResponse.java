package sa.com.mcp.ai.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successfully issuing a disabled parking card.")
public record ParkingCardResponse(

    @Schema(
        description = "The unique identifier of the newly issued parking card (UUID).",
        example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
    )
    String id,

    @Schema(
        description = "The beneficiary's unique identifier.",
        example = "u100"
    )
    String userId,

    @Schema(
        description = "The beneficiary's full name as printed on the card.",
        example = "Ahmad Ali"
    )
    String userName,

    @Schema(
        description = "The ISO-8601 timestamp when the parking card was issued.",
        example = "2026-04-16T12:00:00Z"
    )
    Instant issuedAt
) {}
