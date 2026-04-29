package sa.com.mcp.ai.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * The full conversation-opening bundle the ai-gateway needs to start a
 * chat for a verified user.
 *
 * <p>Unlike its predecessor {@code UserContextResponse}, this DTO ships
 * the fully-rendered {@code systemPrompt} — the persona template merged
 * with the verified-user context block — so the gateway can inject it
 * verbatim as the first message without owning any prompt-composition
 * logic. Service→tool allowlist derivation also lives on this side.
 *
 * <p>Fields are intentionally minimal: the gateway never needs raw
 * services or role strings at runtime once the prompt is composed.
 */
@Schema(description = "Ready-to-use chat context bundle (prompt + tools) for the ai-gateway.")
public record ChatContextResponse(

    @Schema(description = "Beneficiary unique identifier.", example = "u100")
    String userId,

    @Schema(description = "Beneficiary full name.", example = "Ahmad Ali")
    String userName,

    @Schema(
        description = "Fully-rendered system prompt — persona template merged "
            + "with the verified-user context block. The gateway injects it as "
            + "the first message of the conversation with no further processing.",
        example = "You are \"HRSD Assistant\" ...\n\n## Verified User Context ..."
    )
    String systemPrompt,

    @Schema(description = "MCP tool names this user is allowed to invoke. Includes get_user_info for every user.")
    List<String> tools
) {}
