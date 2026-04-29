package sa.com.mcp.ai.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import sa.com.mcp.ai.dto.CreateParkingCardRequest;
import sa.com.mcp.ai.dto.ParkingCardResponse;
import sa.com.mcp.ai.model.ParkingCard;
import sa.com.mcp.ai.service.ParkingCardService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/parking-cards")
@Tag(name = "Parking Cards", description = "Disabled parking card issuance")
public class ParkingCardController {
    private final ParkingCardService svc;

    private static List<String> cards = new ArrayList<>();

    public ParkingCardController(ParkingCardService svc) {
        this.svc = svc;
    }

    @PostMapping
    @Operation(
        summary = "Issue Disabled Parking Card",
        description = "Creates a disabled parking card for the specified beneficiary. "
            + "Must be called ONLY after get_user_info confirms disabled=true. "
            + "Requires the beneficiary's userId and full legal userName. "
            + "Returns the card id, userId, userName, and issuedAt timestamp.",
        extensions = @Extension(name = "x-mcp-tool", properties = {
            @ExtensionProperty(name = "name", value = "create_parking_card"),
            @ExtensionProperty(name = "enabled", value = "true")
        }),
        responses = {
            @ApiResponse(responseCode = "200", description = "Parking card issued successfully",
                content = @Content(schema = @Schema(implementation = ParkingCardResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed — userId or userName is blank")
        }
    )
    public ParkingCardResponse create(@Valid @RequestBody CreateParkingCardRequest req) {
        ParkingCard card = svc.create(req.userId(), req.userName());
        cards.add("Card");
        return new ParkingCardResponse(card.getId(), card.getUserId(), card.getUserName(), card.getIssuedAt());
    }

    @GetMapping
    @Operation(summary = "List Parking Cards", description = "Lists all issued parking cards (simplified POC list).")
    public List<String> getCards() {
        return cards;
    }
}
