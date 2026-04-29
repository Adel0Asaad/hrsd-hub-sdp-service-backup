package sa.com.mcp.ai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import sa.com.mcp.ai.dto.AuthenticationModel;
import sa.com.mcp.ai.dto.ChatContextResponse;
import sa.com.mcp.ai.dto.ServicesResponse;
import sa.com.mcp.ai.dto.UserResponse;
import sa.com.mcp.ai.model.User;
import sa.com.mcp.ai.service.ChatContextService;
import sa.com.mcp.ai.service.UserService;
import sa.com.mcp.ai.service.UserServicesService;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User profile, authentication, and chat-context bundle")
public class UserController {

    private final UserService svc;
    private final UserServicesService userServicesService;
    private final ChatContextService chatContextService;

    public UserController(
            UserService svc,
            UserServicesService userServicesService,
            ChatContextService chatContextService
    ) {
        this.svc = svc;
        this.userServicesService = userServicesService;
        this.chatContextService = chatContextService;
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get Beneficiary Profile",
        description = "Fetch the beneficiary profile and eligibility flag. "
            + "Returns the user's id, name, disability status, and coarse-grained role. "
            + "System prompts are composed server-side and never returned on this endpoint — "
            + "see /api/users/{id}/chat-context for the ready-to-use prompt bundle.",
        extensions = @Extension(name = "x-mcp-tool", properties = {
            @ExtensionProperty(name = "name", value = "get_user_info"),
            @ExtensionProperty(name = "enabled", value = "true")
        }),
        responses = {
            @ApiResponse(responseCode = "200", description = "User profile found",
                content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found for the given id")
        }
    )
    public UserResponse get(
        @Parameter(
            description = "Beneficiary unique identifier, e.g. 'u100', 'u200', 'u300', 'u400'.",
            required = true,
            example = "u100",
            schema = @Schema(type = "string", minLength = 1)
        )
        @PathVariable String id
    ) {
        User u = svc.getRequired(id);
        return new UserResponse(u.getId(), u.getName(), u.isDisabled(), u.getRole());
    }

    @PostMapping("/login")
    @Operation(
        summary = "Login",
        description = "Authenticate a user by userId and password. "
            + "Returns the full user profile on success. In this POC, any non-empty password is accepted.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Login successful",
                content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found for the given userId")
        }
    )
    public UserResponse login(@RequestBody AuthenticationModel authenticationModel) {
        User u = svc.getRequired(authenticationModel.userId());
        return new UserResponse(u.getId(), u.getName(), u.isDisabled(), u.getRole());
    }

    @GetMapping("/{id}/services")
    @Operation(
        summary = "Get User Services",
        description = "List all services assigned to a user. "
            + "Each service has an English and Arabic name and drives the MCP tool allowlist.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Services list returned",
                content = @Content(schema = @Schema(implementation = ServicesResponse.class)))
        }
    )
    public ServicesResponse getServices(
        @Parameter(
            description = "Beneficiary unique identifier.",
            required = true,
            example = "u100",
            schema = @Schema(type = "string", minLength = 1)
        )
        @PathVariable String id
    ) {
        return new ServicesResponse(userServicesService.getUserServicesByUserId(id));
    }

    @GetMapping("/{id}/chat-context")
    @Operation(
        summary = "Get Chat Context Bundle",
        description = "Returns the full bundle the ai-gateway injects to open a conversation "
            + "on behalf of a verified user: profile identifiers, the fully-rendered system prompt "
            + "(persona template merged with the verified-user context block), and the derived "
            + "MCP tool allowlist. The gateway injects this verbatim — all prompt-composition and "
            + "tool-eligibility policy is owned by sdp-service.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Bundle composed",
                content = @Content(schema = @Schema(implementation = ChatContextResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found for the given id")
        }
    )
    public ChatContextResponse getChatContext(
        @Parameter(
            description = "Beneficiary unique identifier.",
            required = true,
            example = "u100",
            schema = @Schema(type = "string", minLength = 1)
        )
        @PathVariable String id
    ) {
        return chatContextService.buildBundle(id);
    }
}
