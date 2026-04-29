package sa.com.mcp.ai.controller;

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
import sa.com.mcp.ai.dto.CreateVacationRequest;
import sa.com.mcp.ai.dto.VacationResponse;
import sa.com.mcp.ai.model.Vacation;
import sa.com.mcp.ai.service.VacationService;

@RestController
@RequestMapping("/api/vacation-requests")
@Tag(name = "Vacations", description = "Vacation request management")
public class VacationController {
    private final VacationService svc;

    public VacationController(VacationService svc) {
        this.svc = svc;
    }

    @PostMapping
    @Operation(
        summary = "Create Vacation Request",
        description = "Creates a vacation request with start and end dates (ISO yyyy-MM-dd format) and a delegate. "
            + "The startDate must be today or a future date. The endDate must be on or after startDate. "
            + "A delegate (another employee) must be specified to cover responsibilities during the vacation. "
            + "The delegate object requires both a userId and full name.",
        extensions = @Extension(name = "x-mcp-tool", properties = {
            @ExtensionProperty(name = "name", value = "create_vacation_request"),
            @ExtensionProperty(name = "enabled", value = "true")
        }),
        responses = {
            @ApiResponse(responseCode = "200", description = "Vacation request created successfully",
                content = @Content(schema = @Schema(implementation = VacationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed — missing or invalid fields "
                + "(e.g. blank userId, null dates, missing delegate info)")
        }
    )
    public VacationResponse create(@Valid @RequestBody CreateVacationRequest req) {
        Vacation vr = svc.create(
                req.userId(),
                req.startDate(),
                req.endDate(),
                req.delegate().userId(),
                req.delegate().name());
        return new VacationResponse(
                vr.getId(),
                vr.getUserId(),
                vr.getStartDate(),
                vr.getEndDate(),
                vr.getDelegateUserId(),
                vr.getDelegateName(),
                vr.getStatus(),
                vr.getCreatedAt());
    }
}
