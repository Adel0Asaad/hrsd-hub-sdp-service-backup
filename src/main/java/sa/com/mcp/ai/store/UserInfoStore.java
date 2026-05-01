package sa.com.mcp.ai.store;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import sa.com.mcp.ai.dto.LoginResponse;

/**
 * In-memory store for user information retrieved during login.
 * This data is used by the MCP server for subsequent operations.
 * 
 * In a production environment, this could be backed by Redis or another
 * distributed cache for horizontal scaling.
 */
@Component
public class UserInfoStore {

    private static final Logger log = LoggerFactory.getLogger(UserInfoStore.class);

    private final ConcurrentHashMap<String, LoginResponse> userInfoByNationalId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, LoginResponse> userInfoByEmployeeId = new ConcurrentHashMap<>();

    /**
     * Stores user info indexed by nationalId and employeeId.
     */
    public void storeUserInfo(String nationalId, LoginResponse userInfo) {
        userInfoByNationalId.put(nationalId, userInfo);
        if (userInfo.employeeId() != null) {
            userInfoByEmployeeId.put(userInfo.employeeId(), userInfo);
        }
        log.debug("Stored user info for nationalId: {}, employeeId: {}", nationalId, userInfo.employeeId());
    }

    /**
     * Retrieves user info by nationalId.
     */
    public Optional<LoginResponse> getByNationalId(String nationalId) {
        return Optional.ofNullable(userInfoByNationalId.get(nationalId));
    }

    /**
     * Retrieves user info by employeeId.
     */
    public Optional<LoginResponse> getByEmployeeId(Long employeeId) {
        return Optional.ofNullable(userInfoByEmployeeId.get(employeeId));
    }

    /**
     * Removes user info (e.g., on logout).
     */
    public void removeUserInfo(String nationalId) {
        LoginResponse removed = userInfoByNationalId.remove(nationalId);
        if (removed != null && removed.employeeId() != null) {
            userInfoByEmployeeId.remove(removed.employeeId());
        }
        log.debug("Removed user info for nationalId: {}", nationalId);
    }

    /**
     * Checks if user info exists for a given nationalId.
     */
    public boolean hasUserInfo(String nationalId) {
        return userInfoByNationalId.containsKey(nationalId);
    }
}
