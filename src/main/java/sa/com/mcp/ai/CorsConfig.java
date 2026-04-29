package sa.com.mcp.ai;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // CORS is scoped to /api/** only. Anything outside this prefix
                // (actuator endpoints, H2 console, Swagger UI, etc.) stays
                // same-origin so the browser surface of this service is
                // explicit and narrow.
                registry.addMapping("/api/**")
                        .allowedOrigins(
                                "http://localhost:8080",
                                "http://localhost:5173",
                                "http://localhost:3000",
                                "https://19e28ad4-59b8-4219-a686-3b065d303788.lovableproject.com",
                                "https://id-preview--19e28ad4-59b8-4219-a686-3b065d303788.lovable.app",
                                "https://preview--ask-me-anything-ai-94.lovable.app",
                                "https://ask-me-anything-ai-94.lovable.app"
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}