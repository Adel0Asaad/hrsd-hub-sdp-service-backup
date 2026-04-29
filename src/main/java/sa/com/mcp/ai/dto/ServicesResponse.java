package sa.com.mcp.ai.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import sa.com.mcp.ai.model.Services;

@Schema(description = "Wrapper containing the list of services assigned to a user.")
public record ServicesResponse(

    @Schema(description = "List of services the user is enrolled in.")
    List<Services> services
) {}
