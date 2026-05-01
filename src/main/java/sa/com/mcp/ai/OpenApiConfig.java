package sa.com.mcp.ai;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        // Use empty path so mcp-server doesn't duplicate the base URL
        Server server = new Server()
            .url("")
            .description("Default server");

        return new OpenAPI()
            .servers(List.of(server));
    }
}
