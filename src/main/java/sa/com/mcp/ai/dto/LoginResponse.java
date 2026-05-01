package sa.com.mcp.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Complete user information returned after login.
 * Contains data from both login and employee details APIs.
 * This data is cached for later use with the MCP server.
 */
@Schema(description = "Complete user information after successful login, including employee details.")
public record LoginResponse(
    // From login response
    @Schema(description = "Access token for subsequent API calls", example = "aHUWI4g6qQ3LjnQZ1AVY")
    String accessToken,

    @Schema(description = "Refresh token for token renewal", example = "YQBjut7uXiKDw4ADXKgJ3ylTGHnx9Rr9ejeVcx3E")
    String refreshToken,

    @Schema(description = "Token expiry time in seconds", example = "3599")
    int expiresIn,

    @Schema(description = "Token type", example = "bearer")
    String tokenType,

    @Schema(description = "Employee ID", example = "77031")
    Long employeeId,

    @Schema(description = "National ID", example = "1068469418")
    String nationalId,

    @Schema(description = "Mobile number", example = "0512222222")
    String mobileNumber,

    @Schema(description = "Employee type", example = "Internal")
    String employeeType,

    // From employee details response
    @Schema(description = "Employee full name", example = "محمد أحمد سليمان العباد")
    String employeeName,

    @Schema(description = "Employee status", example = "Active - قسم الرواتب")
    String employeeStatus,

    @Schema(description = "Employee email address", example = "ah.ibrahim@hrsd.gov.sa")
    String emailAddress,

    @Schema(description = "Work location ID", example = "21937")
    Long workLocation,

    @Schema(description = "Work location name", example = "مقر الوزارة الرئيسي - مبنى 10")
    String workLocationName,

    @Schema(description = "Actual department", example = "قسم الرواتب")
    String actualDepartment,

    @Schema(description = "Years of service", example = "14.53")
    Double serviceYears,

    @Schema(description = "Employee rank", example = "الرسميين-السابعة")
    String rank,

    @Schema(description = "Job title", example = "باحث عمليات موارد بشرية")
    String title,

    @Schema(description = "Gender", example = "Male")
    String gender,

    @Schema(description = "Nationality", example = "سعودي")
    String nationality,

    @Schema(description = "Phone extension", example = "2222")
    String extension,

    @Schema(description = "Mobile phone", example = "0512222222")
    String mobile,

    @Schema(description = "Address", example = "Saudi Arabia.6662.Al Aziziyah Dist,.Al Qatrun.RIYADH.14513.3347.22")
    String address,

    @Schema(description = "Department", example = "الادارة العامة للموارد البشرية")
    String department,

    @Schema(description = "Classification", example = "18")
    String classification,

    @Schema(description = "Address ID", example = "68272")
    Long addressId
) {}
