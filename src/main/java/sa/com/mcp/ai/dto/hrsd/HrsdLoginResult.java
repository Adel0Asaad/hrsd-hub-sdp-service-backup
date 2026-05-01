package sa.com.mcp.ai.dto.hrsd;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HrsdLoginResult(
    @JsonProperty("access_token")
    String accessToken,
    
    @JsonProperty("refresh_token")
    String refreshToken,
    
    String scope,
    
    @JsonProperty("expires_in")
    int expiresIn,
    
    @JsonProperty("token_type")
    String tokenType,
    
    Long employeeId,
    
    String nationalId,
    
    String mobileNumber,
    
    String employeeType
) {}
