package sa.com.mcp.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
@Tag(name = "Medical Device Aid", description = "Assistive device listing and aid request management")
public class MedicalDeviceAidPocController {

  private static final AtomicLong SEQ = new AtomicLong(10000);
  private static final Map<String, MedicalAidRequestRecord> REQUESTS = new ConcurrentHashMap<>();

  // ────────────────────────────────────────────────────────────────
  //  1) List assistive devices
  // ────────────────────────────────────────────────────────────────

  @GetMapping("/assistive-devices")
  @Operation(
      summary = "List Assistive Devices",
      description = "Returns all available assistive devices with their deviceCode and deviceName. "
          + "Call this BEFORE submitting a medical device aid request so the user can choose a device. "
          + "No input parameters are required.",
      extensions = @Extension(name = "x-mcp-tool", properties = {
          @ExtensionProperty(name = "name", value = "list_assistive_devices"),
          @ExtensionProperty(name = "enabled", value = "true"),
          // `render` tells the gateway how to present this tool's result
          // without any gateway-side coupling to the tool name. `parseValue`
          // makes springdoc emit the value as a nested JSON object rather
          // than a literal string — the ai-gateway reads it from
          // `_meta.render` on the MCP tool descriptor.
          @ExtensionProperty(
              name = "render",
              parseValue = true,
              value = "{\"kind\":\"gallery\",\"itemCode\":\"deviceCode\",\"itemName\":\"deviceName\"}"
          )
      }),
      responses = {
          @ApiResponse(responseCode = "200", description = "List of available assistive devices",
              content = @Content(array = @ArraySchema(
                  schema = @Schema(implementation = AssistiveDeviceDto.class))))
      }
  )
  public List<AssistiveDeviceDto> listAssistiveDevices() {
    return List.of(
        new AssistiveDeviceDto("WHEELCHAIR", "كرسي متحرك"),
        new AssistiveDeviceDto("HEARING_AID", "سماعة طبية"),
        new AssistiveDeviceDto("WALKER", "مشاية"),
        new AssistiveDeviceDto("CRUTCHES", "عكازات")
    );
  }

  // ────────────────────────────────────────────────────────────────
  //  2) Submit medical device aid request
  // ────────────────────────────────────────────────────────────────

  @PostMapping("/medical-device-aid/requests/submit")
  @Operation(
      summary = "Submit Medical Device Aid Request",
      description = "Submits a medical device aid request for ONE assistive device. "
          + "Required flow before calling this endpoint: "
          + "(1) Call get_user_info to confirm the user has disabled=true. "
          + "(2) Call list_assistive_devices so the user can choose a deviceCode. "
          + "(3) The user must accept the declaration (declarationAccepted=true). "
          + "(4) Submit with userId, deviceCode, and declarationAccepted=true. "
          + "Returns a requestId and status on success.",
      extensions = @Extension(name = "x-mcp-tool", properties = {
          @ExtensionProperty(name = "name", value = "submit_medical_device_aid_request"),
          @ExtensionProperty(name = "enabled", value = "true")
      }),
      responses = {
          @ApiResponse(responseCode = "200", description = "Request submitted successfully",
              content = @Content(schema = @Schema(implementation = SubmitMedicalAidResponse.class))),
          @ApiResponse(responseCode = "400", description = "Validation failed — missing userId, missing deviceCode, "
              + "or declarationAccepted is false/null"),
          @ApiResponse(responseCode = "403", description = "User is not eligible for this service")
      }
  )
  public ResponseEntity<?> submit(@RequestBody SubmitMedicalAidRequest req) {

    if (req.userId == null || req.userId.isBlank()) {
      return ResponseEntity.badRequest().body(error("Missing userId"));
    }
    if (req.deviceCode == null || req.deviceCode.isBlank()) {
      return ResponseEntity.badRequest().body(error("Missing deviceCode"));
    }
    if (!Boolean.TRUE.equals(req.declarationAccepted)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(error("Declaration must be accepted (declarationAccepted must be true)"));
    }

    if (req.userId.toLowerCase().contains("blocked")) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(error("User not eligible for this service (POC simulated)"));
    }

    String requestId = "REQ-" + SEQ.incrementAndGet();

    MedicalAidRequestRecord record = new MedicalAidRequestRecord(
        requestId,
        req.userId,
        req.deviceCode,
        "SUBMITTED",
        "تم تقديم طلب الأجهزة الطبية",
        Instant.now().toString()
    );

    REQUESTS.put(requestId, record);

    return ResponseEntity.ok(new SubmitMedicalAidResponse(
        requestId,
        record.status,
        record.summary
    ));
  }

  // ────────────────────────────────────────────────────────────────
  //  3) Get a single request by requestId
  // ────────────────────────────────────────────────────────────────

  @GetMapping("/medical-device-aid/requests/{requestId}")
  @Operation(
      summary = "Get Medical Device Aid Request Status",
      description = "Retrieves a single medical device aid request by its unique requestId. "
          + "Returns the full record including userId, deviceCode, status, summary, and creation timestamp.",
      extensions = @Extension(name = "x-mcp-tool", properties = {
          @ExtensionProperty(name = "name", value = "get_medical_device_aid_request"),
          @ExtensionProperty(name = "enabled", value = "true")
      }),
      responses = {
          @ApiResponse(responseCode = "200", description = "Request record found",
              content = @Content(schema = @Schema(implementation = MedicalAidRequestRecord.class))),
          @ApiResponse(responseCode = "404", description = "No request found with the given requestId")
      }
  )
  public ResponseEntity<?> get(
      @Parameter(
          description = "The unique request identifier returned when the request was submitted, e.g. 'REQ-10001'.",
          required = true,
          example = "REQ-10001",
          schema = @Schema(type = "string", minLength = 1)
      )
      @PathVariable String requestId
  ) {
    MedicalAidRequestRecord record = REQUESTS.get(requestId);
    if (record == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Request not found"));
    }
    return ResponseEntity.ok(record);
  }

  // ────────────────────────────────────────────────────────────────
  //  4) List requests by userId
  // ────────────────────────────────────────────────────────────────

  @GetMapping("/medical-device-aid/requests")
  @Operation(
      summary = "List Medical Device Aid Requests (By User)",
      description = "Lists all medical device aid requests submitted by a specific beneficiary, "
          + "sorted by creation date. Requires the userId as a query parameter.",
      extensions = @Extension(name = "x-mcp-tool", properties = {
          @ExtensionProperty(name = "name", value = "list_medical_device_aid_requests"),
          @ExtensionProperty(name = "enabled", value = "true")
      }),
      responses = {
          @ApiResponse(responseCode = "200", description = "List of requests for the user",
              content = @Content(array = @ArraySchema(
                  schema = @Schema(implementation = MedicalAidRequestRecord.class)))),
          @ApiResponse(responseCode = "400", description = "Missing or blank userId parameter")
      }
  )
  public ResponseEntity<?> listByUser(
      @Parameter(
          description = "The beneficiary's unique identifier to filter requests by, e.g. 'u100'.",
          required = true,
          example = "u100",
          schema = @Schema(type = "string", minLength = 1)
      )
      @RequestParam("userId") String userId
  ) {
    if (userId == null || userId.isBlank()) {
      return ResponseEntity.badRequest().body(error("Missing userId"));
    }

    List<MedicalAidRequestRecord> list = REQUESTS.values().stream()
        .filter(r -> r.userId.equals(userId))
        .sorted(Comparator.comparing(r -> r.createdAt))
        .toList();

    return ResponseEntity.ok(list);
  }

  // ────────────────────────────────────────────────────────────────
  //  Helpers
  // ────────────────────────────────────────────────────────────────

  private Map<String, Object> error(String message) {
    return Map.of("success", false, "message", message);
  }

  // ────────────────────────────────────────────────────────────────
  //  DTOs (fully documented for OpenAPI / LLM consumption)
  // ────────────────────────────────────────────────────────────────

  @Schema(description = "An available assistive device that can be requested.")
  public static class AssistiveDeviceDto {

    @Schema(
        description = "Unique code identifying the device type. Use this value when submitting a medical device aid request.",
        example = "WHEELCHAIR",
        allowableValues = {"WHEELCHAIR", "HEARING_AID", "WALKER", "CRUTCHES"}
    )
    public String deviceCode;

    @Schema(
        description = "Human-readable Arabic name of the device.",
        example = "كرسي متحرك"
    )
    public String deviceName;

    public AssistiveDeviceDto(String deviceCode, String deviceName) {
      this.deviceCode = deviceCode;
      this.deviceName = deviceName;
    }
  }

  @Schema(description = "Request body to submit a medical device aid request.")
  public static class SubmitMedicalAidRequest {

    @Schema(
        description = "The unique identifier of the beneficiary submitting the request. "
            + "Must match an existing user with disabled=true.",
        example = "u100",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minLength = 1
    )
    public String userId;

    @Schema(
        description = "The code of the assistive device being requested. "
            + "Must be one of the codes returned by the list_assistive_devices endpoint "
            + "(e.g. WHEELCHAIR, HEARING_AID, WALKER, CRUTCHES).",
        example = "WHEELCHAIR",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minLength = 1,
        allowableValues = {"WHEELCHAIR", "HEARING_AID", "WALKER", "CRUTCHES"}
    )
    public String deviceCode;

    @Schema(
        description = "Optional body measurements relevant to the device (e.g. height, weight, arm length). "
            + "Pass as a JSON object with string keys and numeric values. Can be null or omitted.",
        example = "{\"height_cm\": 175, \"weight_kg\": 80}",
        nullable = true
    )
    public Map<String, Object> measurements;

    @Schema(
        description = "The user must explicitly accept the terms and conditions declaration before submitting. "
            + "This MUST be true for the request to be accepted. If false or null, the request is rejected with HTTP 400.",
        example = "true",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    public Boolean declarationAccepted;
  }

  @Schema(description = "Response returned after successfully submitting a medical device aid request.")
  public static class SubmitMedicalAidResponse {

    @Schema(
        description = "The unique request identifier. Save this to check the request status later.",
        example = "REQ-10001"
    )
    public String requestId;

    @Schema(
        description = "The current status of the request.",
        example = "SUBMITTED",
        allowableValues = {"SUBMITTED", "IN_REVIEW", "APPROVED", "REJECTED"}
    )
    public String status;

    @Schema(
        description = "An Arabic summary message confirming the submission.",
        example = "تم تقديم طلب الأجهزة الطبية"
    )
    public String summary;

    public SubmitMedicalAidResponse(String requestId, String status, String summary) {
      this.requestId = requestId;
      this.status = status;
      this.summary = summary;
    }
  }

  @Schema(description = "A stored medical device aid request record with full details.")
  public static class MedicalAidRequestRecord {

    @Schema(description = "The unique request identifier.", example = "REQ-10001")
    public String requestId;

    @Schema(description = "The beneficiary who submitted the request.", example = "u100")
    public String userId;

    @Schema(description = "The assistive device code that was requested.", example = "WHEELCHAIR")
    public String deviceCode;

    @Schema(
        description = "The current processing status of the request.",
        example = "SUBMITTED",
        allowableValues = {"SUBMITTED", "IN_REVIEW", "APPROVED", "REJECTED"}
    )
    public String status;

    @Schema(description = "An Arabic summary of the request.", example = "تم تقديم طلب الأجهزة الطبية")
    public String summary;

    @Schema(description = "ISO-8601 timestamp when the request was created.", example = "2026-04-16T12:00:00Z")
    public String createdAt;

    public MedicalAidRequestRecord(String requestId, String userId, String deviceCode,
                                    String status, String summary, String createdAt) {
      this.requestId = requestId;
      this.userId = userId;
      this.deviceCode = deviceCode;
      this.status = status;
      this.summary = summary;
      this.createdAt = createdAt;
    }
  }
}
