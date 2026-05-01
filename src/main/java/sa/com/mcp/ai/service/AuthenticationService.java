package sa.com.mcp.ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import sa.com.mcp.ai.client.HrsdClient;
import sa.com.mcp.ai.dto.LoginResponse;
import sa.com.mcp.ai.dto.hrsd.HrsdEmployeeData;
import sa.com.mcp.ai.dto.hrsd.HrsdEmployeeDetailsResponse;
import sa.com.mcp.ai.dto.hrsd.HrsdLoginResponse;
import sa.com.mcp.ai.dto.hrsd.HrsdLoginResult;
import sa.com.mcp.ai.store.UserInfoStore;

@Service
public class AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final HrsdClient hrsdClient;
    private final UserInfoStore userInfoStore;

    public AuthenticationService(HrsdClient hrsdClient, UserInfoStore userInfoStore) {
        this.hrsdClient = hrsdClient;
        this.userInfoStore = userInfoStore;
    }

    /**
     * Authenticates user against HRSD API and retrieves employee details.
     * The combined user info is stored for later usage with MCP server.
     */
    public LoginResponse login(String username, String password) {
        // Step 1: Call HRSD login API

        log.info("Logging in with username: {}, and password: {}", username, password);
        HrsdLoginResponse loginResponse = hrsdClient.login(username, password);
        HrsdLoginResult loginResult = loginResponse.result();

        if (loginResult.nationalId() == null) {
            log.error("Login response missing nationalId for user: {}", username);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid login response: missing nationalId");
        }

        // Step 2: Fetch employee details using nationalId
        HrsdEmployeeDetailsResponse employeeResponse = hrsdClient.getEmployeeDetails(
                loginResult.nationalId(),
                loginResult.accessToken()
        );
        HrsdEmployeeData employeeData = employeeResponse.data();

        // Step 3: Build combined response
        LoginResponse response = new LoginResponse(
                loginResult.accessToken(),
                loginResult.refreshToken(),
                loginResult.expiresIn(),
                loginResult.tokenType(),
                loginResult.employeeId(),
                loginResult.nationalId(),
                loginResult.mobileNumber(),
                loginResult.employeeType(),
                employeeData.extractName(),
                employeeData.employeeStatus(),
                employeeData.emailAddress(),
                employeeData.workLocation(),
                employeeData.workLocationName(),
                employeeData.actualDepartment(),
                employeeData.serviceYears(),
                employeeData.rank(),
                employeeData.title(),
                employeeData.gender(),
                employeeData.nationality(),
                employeeData.extension(),
                employeeData.mobile(),
                employeeData.address(),
                employeeData.department(),
                employeeData.classification(),
                employeeData.addressId()
        );

        // Step 4: Store user info for MCP server usage
        userInfoStore.storeUserInfo(loginResult.nationalId(), response);
        log.info("User info stored for nationalId: {} - Employee: {}", 
                loginResult.nationalId(), employeeData.extractName());

        return response;
    }

    /**
     * Retrieves stored user info by nationalId.
     * Used by MCP server to access user details after login.
     */
    public LoginResponse getStoredUserInfo(String nationalId) {
        return userInfoStore.getByNationalId(nationalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, 
                        "User info not found for nationalId: " + nationalId
                ));
    }
}
