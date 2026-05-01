package sa.com.mcp.ai.dto.hrsd;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HrsdResponseHeader(
    @JsonProperty("requestID")
    String requestId,
    
    HrsdResponseStatus status
) {}
