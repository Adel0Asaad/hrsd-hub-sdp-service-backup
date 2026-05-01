package sa.com.mcp.ai.dto.hrsd;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "HRSD login request payload.")
public record HrsdLoginRequest(
    @Schema(description = "User's username", example = "ah.ibrahim")
    String username,
    
    @Schema(description = "User's password")
    String password
) {}
