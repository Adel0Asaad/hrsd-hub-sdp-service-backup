package sa.com.mcp.ai.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import sa.com.mcp.ai.dto.hrsd.HrsdEmployeeDetailsResponse;
import sa.com.mcp.ai.dto.hrsd.HrsdLoginRequest;
import sa.com.mcp.ai.dto.hrsd.HrsdLoginResponse;

@Component
public class HrsdClient {

    private static final Logger log = LoggerFactory.getLogger(HrsdClient.class);

    private final RestClient restClient;
    private final String clientId;
    private final String clientSecret;
    private final String baseUrl;

    public HrsdClient(
            @Value("${hrsd.api.base-url}") String baseUrl,
            @Value("${hrsd.api.client-id}") String clientId,
            @Value("${hrsd.api.client-secret}") String clientSecret
    ) {
        this.baseUrl = baseUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-HRSD-Client-Id", clientId)
                .defaultHeader("X-HRSD-Client-Secret", clientSecret)
                .build();
    }

    public HrsdLoginResponse login(String username, String password) {
        log.info("Calling HRSD login API for user: {}", username);
        
        HrsdLoginRequest request = new HrsdLoginRequest(username, password);
        
        try {
            HrsdLoginResponse response = restClient.post()
                    .uri("/superapp/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(HrsdLoginResponse.class);
            
            if (response == null || !response.isSuccess()) {
                String errorCode = response != null && response.header() != null && response.header().status() != null 
                        ? response.header().status().code() 
                        : "UNKNOWN";
                String errorDesc = response != null && response.header() != null && response.header().status() != null 
                        ? response.header().status().description() 
                        : "Login failed";
                log.error("HRSD login failed with code: {} - {}", errorCode, errorDesc);
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login failed: " + errorDesc);
            }
            
            log.info("HRSD login successful for employee ID: {}", response.result().employeeId());
            return response;
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error calling HRSD login API", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "HRSD service unavailable: " + e.getMessage());
        }
    }

    public HrsdEmployeeDetailsResponse getEmployeeDetails(String nationalId, String accessToken) {
        log.info("Fetching employee details for nationalId: {}", nationalId);
        
        try {
            HrsdEmployeeDetailsResponse response = restClient.get()
                    .uri("/superapp/employee/details/{nationalId}", nationalId)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(HrsdEmployeeDetailsResponse.class);
            
            if (response == null || !response.isSuccess()) {
                String errorCode = response != null && response.header() != null && response.header().status() != null 
                        ? response.header().status().code() 
                        : "UNKNOWN";
                String errorDesc = response != null && response.header() != null && response.header().status() != null 
                        ? response.header().status().description() 
                        : "Failed to fetch employee details";
                log.error("HRSD employee details fetch failed with code: {} - {}", errorCode, errorDesc);
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to fetch employee details: " + errorDesc);
            }
            
            log.info("Successfully fetched employee details for: {}", response.data().extractName());
            return response;
            
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error calling HRSD employee details API", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "HRSD service unavailable: " + e.getMessage());
        }
    }
}
