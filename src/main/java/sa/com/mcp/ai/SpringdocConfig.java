//package sa.com.mcp.ai;
//
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.servers.Server;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * Springdoc configuration to advertise the application's context path in the OpenAPI spec.
// *
// * This config uses OpenAPI Server objects (the standard mechanism) to tell external
// * tools like MCP where the actual service endpoints are located. Instead of modifying
// * the paths themselves, we declare the server URL as the context path, and clients
// * will prepend it when making requests.
// */
//@Configuration
//public class SpringdocConfig {
//
//    @Value("${server.servlet.context-path:}")
//    private String contextPath;
//
//    @Bean
//    public OpenAPI customOpenAPI() {
//        OpenAPI openAPI = new OpenAPI();
//
//        // Only add server if context path is configured and not just "/"
//        if (contextPath != null && !contextPath.isEmpty() && !contextPath.equals("/")) {
//            openAPI.addServersItem(new Server()
//                    .url(contextPath)
//                    .description("Application Context Path"));
//        }
//
//        return openAPI;
//    }
//}
