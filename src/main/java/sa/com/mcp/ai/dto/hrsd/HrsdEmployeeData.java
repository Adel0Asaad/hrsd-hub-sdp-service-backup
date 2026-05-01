package sa.com.mcp.ai.dto.hrsd;

public record HrsdEmployeeData(
    String employeeName,
    String employeeStatus,
    String image,
    String emailAddress,
    Integer casualLeaves,
    Integer businessMission,
    Double oldVacationCredit,
    Double currentVacationCredit,
    Double totalVacationCredit,
    Long workLocation,
    String workLocationName,
    String actualDepartment,
    Double serviceYears,
    String rank,
    String title,
    String gender,
    String nationality,
    String extension,
    String mobile,
    String address,
    String department,
    String classification,
    String employeeNumber,
    String konya,
    String bannerImage,
    Long addressId,
    Long employeeId
) {
    /**
     * Extracts only the name part from employeeName field.
     * Input: "محمد أحمد سليمان العباد ( 1010072770 )"
     * Output: "محمد أحمد سليمان العباد"
     */
    public String extractName() {
        if (employeeName == null) {
            return null;
        }
        int parenIndex = employeeName.indexOf('(');
        if (parenIndex > 0) {
            return employeeName.substring(0, parenIndex).trim();
        }
        return employeeName.trim();
    }
}
