package sa.com.mcp.ai.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import sa.com.mcp.ai.dto.ChatContextResponse;
import sa.com.mcp.ai.model.Services;
import sa.com.mcp.ai.model.User;

/**
 * Composes the chat-context bundle returned by {@code GET /api/users/{id}/chat-context}.
 *
 * <p>Responsibilities — all the policy that used to sit in the ai-gateway:
 * <ol>
 *   <li>Fetch the authenticated user and their assigned services.</li>
 *   <li>Derive the MCP tool allowlist from service names.</li>
 *   <li>Resolve the persona template from {@link PromptCatalog}.</li>
 *   <li>Render a "verified user context" block so the LLM never re-verifies
 *       identity, and forbid re-executing mutating actions already visible
 *       in history.</li>
 *   <li>Return a {@link ChatContextResponse} the gateway can inject verbatim.</li>
 * </ol>
 *
 * <p>Keeping composition here means the gateway stays a pure orchestrator —
 * it just accepts the bundle and forwards the prompt + tool allowlist
 * through to the LLM.
 */
@Service
public class ChatContextService {

    /**
     * Static policy: which MCP tools each enrolled service grants access to.
     * Using English service names as keys because they are the stable
     * identifier — Arabic names are for display.
     *
     * <p>{@code get_user_info} is granted to every user and is added
     * unconditionally by {@link #deriveTools}; it does not appear here.
     */
    private static final Map<String, List<String>> SERVICE_TOOL_MAP = Map.of(
            "Disabled Parking Card", List.of("create_parking_card"),
            "Medical Device Service", List.of(
                    // "list_assistive_devices",
                    // "submit_medical_device_aid_request",
                    // "get_medical_device_aid_request",
                    // "list_medical_device_aid_requests",
                    "submit_disability_evaluation_request",
                    // "generate_hospital_letter",
                    "validate_disability_submission_eligibility"
                    // "get_available_services_with_registration_status"
            ),
            "Maid Service", List.of("request_house_maid"),
            "Home Checkup", List.of("request_home_checkup")
    );

    private final UserService userService;
    private final UserServicesService userServicesService;
    private final PromptCatalog promptCatalog;

    public ChatContextService(
            UserService userService,
            UserServicesService userServicesService,
            PromptCatalog promptCatalog
    ) {
        this.userService = userService;
        this.userServicesService = userServicesService;
        this.promptCatalog = promptCatalog;
    }

    /**
     * Builds the complete context bundle for a verified user. Throws the
     * standard Spring {@code ResponseStatusException(NOT_FOUND)} via
     * {@link UserService#getRequired(String)} if the user doesn't exist.
     */
    public ChatContextResponse buildBundle(String userId) {
        User user = userService.getRequired(userId);
        List<Services> services = userServicesService.getUserServicesByUserId(userId);

        List<String> tools = deriveTools(services);
        String systemPrompt = composeSystemPrompt(user, services);

        return new ChatContextResponse(
                user.getId(),
                user.getName(),
                systemPrompt,
                tools
        );
    }

    /* ------------------------------------------------------------------ */
    /*  Tool allowlist                                                     */
    /* ------------------------------------------------------------------ */

    /**
     * Derives the MCP tool allowlist from the user's assigned services.
     * {@code get_user_info} is always included first; other tools are added
     * in the order their services appear, de-duplicated.
     */
    List<String> deriveTools(List<Services> services) {
        // LinkedHashSet preserves insertion order and de-duplicates.
        Set<String> tools = new LinkedHashSet<>();
        tools.add("get_user_info");
        for (Services s : services) {
            List<String> mapped = SERVICE_TOOL_MAP.get(s.getNameEn());
            if (mapped != null) {
                tools.addAll(mapped);
            }
        }
        return List.copyOf(tools);
    }

    /* ------------------------------------------------------------------ */
    /*  System prompt composition                                          */
    /* ------------------------------------------------------------------ */

    String composeSystemPrompt(User user, List<Services> services) {
        PromptCatalog.PromptTemplate template = promptCatalog.resolve(user.getRole());
        String contextBlock = renderUserContextBlock(user, services);
        return template.template() + "\n\n" + contextBlock;
    }

    /**
     * Renders the verified-user block appended to the persona prompt on the
     * first turn. Purpose — and wording — matches the original
     * {@code renderUserContextBlock} the gateway used to own. Goals:
     * <ul>
     *   <li>Tell the LLM who it is talking to so it never re-verifies identity.</li>
     *   <li>Give it the enrolled-services list as INTERNAL routing context,
     *       not something to read aloud to the user.</li>
     *   <li>Forbid re-executing a mutating action already visible in history.</li>
     * </ul>
     */
    String renderUserContextBlock(User user, List<Services> services) {
        List<String> serviceLines = new ArrayList<>();
        if (services.isEmpty()) {
            serviceLines.add("  - (none)");
        } else {
            for (Services s : services) {
                serviceLines.add("  - " + s.getNameEn() + " (" + s.getNameAr() + ")");
            }
        }

        List<String> lines = new ArrayList<>();
        lines.add("## Verified User Context (internal — do NOT read aloud)");
        lines.add(
                "The platform has already authenticated this user. Treat the following "
                        + "as ground truth and do NOT ask the user to provide or confirm their "
                        + "ID, name, role, or disability status.");
        lines.add("");
        lines.add("- User ID: " + user.getId());
        lines.add("- Name: " + user.getName());
        lines.add("- Disabled: " + user.isDisabled());
        lines.add("- Role: " + user.getRole());
        lines.add("- Enrolled services (for internal routing only):");
        lines.addAll(serviceLines);
        lines.add("");
        lines.add("Usage rules:");
        lines.add(
                "1. When calling a tool that needs a user identifier, use the User ID above "
                        + "directly — never ask the user for it.");
        lines.add(
                "2. On the first reply, greet the user by their first name in a single short, "
                        + "warm sentence and ask what they need. Do NOT list or describe their "
                        + "enrolled services — that list is for YOUR tool-selection only.");
        lines.add(
                "3. Only surface a specific service name once the user has expressed intent "
                        + "that points to it.");
        lines.add(
                "4. Do NOT re-execute a mutating tool the conversation history already shows "
                        + "as successfully completed for this user. If the user's follow-up is "
                        + "ambiguous, treat it as a status/inquiry question unless they "
                        + "explicitly ask to submit another one.");
        lines.add(
                "5. Ask the user only for information that is not already in this context or "
                        + "in the conversation history.");

        return String.join("\n", lines);
    }

    /** Exposed for tests that want to assert the policy table without reflection. */
    public static Map<String, List<String>> serviceToolMapView() {
        return Collections.unmodifiableMap(SERVICE_TOOL_MAP);
    }
}
