package sa.com.mcp.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Beneficiary profile returned on the public API.
 *
 * <p><b>Deliberately does not include the system prompt.</b> System prompts
 * are gateway-owned policy and are never exposed to clients. The response
 * carries a coarse-grained {@code role} that clients echo back on
 * {@code /chat} requests; the gateway maps role → persona prompt server-side.
 */
@Schema(description = "Beneficiary profile returned after login or profile lookup.")
public record UserResponse(

    @Schema(
        description = "The unique identifier of the beneficiary.",
        example = "u100"
    )
    String id,

    @Schema(
        description = "The full name of the beneficiary.",
        example = "Ahmad Ali"
    )
    String name,

    @Schema(
        description = "Whether the user has a registered disability. "
            + "When true, the user is eligible for disability-specific services such as parking cards and medical device aid.",
        example = "true"
    )
    boolean disabled,

    @Schema(
        description = "Coarse-grained persona role. Drives system-prompt selection in the ai-gateway. "
            + "Known values: DISABILITY, ELDERLY, GENERAL.",
        example = "DISABILITY"
    )
    String role
) {}
