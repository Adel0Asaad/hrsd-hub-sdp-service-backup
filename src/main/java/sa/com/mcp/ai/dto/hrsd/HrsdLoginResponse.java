package sa.com.mcp.ai.dto.hrsd;

public record HrsdLoginResponse(
    HrsdResponseHeader header,
    HrsdLoginResult result
) {
    public boolean isSuccess() {
        return header != null && 
               header.status() != null && 
               "I000000".equals(header.status().code());
    }
}
