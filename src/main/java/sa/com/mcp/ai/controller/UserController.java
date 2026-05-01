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
import sa.com.mcp.ai.dto.LoginResponse;
import sa.com.mcp.ai.dto.ServicesResponse;
import sa.com.mcp.ai.dto.UserResponse;
import sa.com.mcp.ai.model.User;
import sa.com.mcp.ai.service.AuthenticationService;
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
    private final AuthenticationService authenticationService;

    public UserController(
            UserService svc,
            UserServicesService userServicesService,
            ChatContextService chatContextService,
            AuthenticationService authenticationService
    ) {
        this.svc = svc;
        this.userServicesService = userServicesService;
        this.chatContextService = chatContextService;
        this.authenticationService = authenticationService;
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
        description = "Authenticate a user against HRSD API and retrieve employee details. "
            + "Returns complete user profile including access token and employee information. "
            + "The user info is stored for later use with the MCP server.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Login successful",
                content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "503", description = "HRSD service unavailable")
        }
    )
    public LoginResponse login(@RequestBody AuthenticationModel authenticationModel) {
        return authenticationService.login(authenticationModel.username(), authenticationModel.password());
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

    @GetMapping("/info/{nationalId}")
    @Operation(
        summary = "Get Stored User Info",
        description = "Retrieve the stored user information by nationalId. "
            + "This endpoint is used by the MCP server to access user details after login.",
        responses = {
            @ApiResponse(responseCode = "200", description = "User info found",
                content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "404", description = "User info not found for the given nationalId")
        }
    )
    public LoginResponse getStoredUserInfo(
        @Parameter(
            description = "National ID of the user.",
            required = true,
            example = "1068469418",
            schema = @Schema(type = "string")
        )
        @PathVariable String nationalId
    ) {
        return authenticationService.getStoredUserInfo(nationalId);
    }
}
