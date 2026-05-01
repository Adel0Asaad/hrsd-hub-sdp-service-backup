package sa.com.mcp.ai.dto.hrsd;

public record HrsdEmployeeDetailsResponse(
    HrsdResponseHeader header,
    HrsdEmployeeData data
) {
    public boolean isSuccess() {
        return header != null && 
               header.status() != null && 
               "I000000".equals(header.status().code());
    }
}
