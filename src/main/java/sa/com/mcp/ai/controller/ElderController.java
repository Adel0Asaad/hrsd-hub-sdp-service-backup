package sa.com.mcp.ai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/elder")
@Tag(name = "Elder Services", description = "House maid and home checkup services for elderly users")
public class ElderController {

    @GetMapping("maid")
    @Operation(
        summary = "Request House Maid (Elderly)",
        description = "Requests a house maid service for an elderly user. "
            + "No input parameters are required — the request is submitted on behalf of the currently authenticated user. "
            + "Returns a confirmation message string.",
        extensions = @Extension(name = "x-mcp-tool", properties = {
            @ExtensionProperty(name = "name", value = "request_house_maid"),
            @ExtensionProperty(name = "enabled", value = "true")
        }),
        responses = {
            @ApiResponse(responseCode = "200", description = "House maid request submitted successfully")
        }
    )
    public String create() {
        return "House maid has been requested";
    }

    @GetMapping("checkup")
    @Operation(
        summary = "Request Home Checkup (Elderly)",
        description = "Requests a home checkup visit for an elderly user. "
            + "No input parameters are required — the request is submitted on behalf of the currently authenticated user. "
            + "Returns a confirmation message string.",
        extensions = @Extension(name = "x-mcp-tool", properties = {
            @ExtensionProperty(name = "name", value = "request_home_checkup"),
            @ExtensionProperty(name = "enabled", value = "true")
        }),
        responses = {
            @ApiResponse(responseCode = "200", description = "Home checkup request submitted successfully")
        }
    )
    public String getCheckup() {
        return "House Checkup has been requested";
    }
}
