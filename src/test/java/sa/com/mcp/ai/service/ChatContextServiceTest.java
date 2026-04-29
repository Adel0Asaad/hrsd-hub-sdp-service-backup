package sa.com.mcp.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import sa.com.mcp.ai.dto.ChatContextResponse;
import sa.com.mcp.ai.model.Services;
import sa.com.mcp.ai.model.User;
import sa.com.mcp.ai.repository.UserRepository;
import sa.com.mcp.ai.repository.UserServiceRepository;

/**
 * Unit tests for {@link ChatContextService}. Repositories are mocked with
 * Mockito so the tests exercise pure composition and tool-derivation
 * logic without spinning up Spring or JPA.
 */
@ExtendWith(MockitoExtension.class)
class ChatContextServiceTest {

    @Mock private UserRepository userRepo;
    @Mock private UserServiceRepository userServiceRepo;

    private PromptCatalog catalog;
    private ChatContextService svc;

    @BeforeEach
    void setUp(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: GENERAL
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      template: "PERSONA_GEN"
                    DISABILITY:
                      persona: "TAMKEEN"
                      version: 1
                      template: "PERSONA_DIS"
                    ELDERLY:
                      persona: "CARE"
                      version: 1
                      template: "PERSONA_ELD"
                """);

        catalog = new PromptCatalog(
                new DefaultResourceLoader(),
                "file:" + file.toAbsolutePath()
        );
        svc = new ChatContextService(
                new UserService(userRepo),
                new UserServicesService(userServiceRepo),
                catalog
        );
    }

    /* ------------------------------------------------------------------ */
    /*  Tool derivation                                                    */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("every user gets get_user_info, even with zero services")
    void baselineToolOnly() {
        List<String> tools = svc.deriveTools(List.of());
        assertThat(tools).containsExactly("get_user_info");
    }

    @Test
    @DisplayName("maps known services to their tool sets, preserving order")
    void mapsKnownServices() {
        List<Services> services = List.of(
                new Services("1", "u100", "Disabled Parking Card", "بطاقة"),
                new Services("2", "u100", "Medical Device Service", "الأجهزة")
        );

        assertThat(svc.deriveTools(services)).containsExactly(
                "get_user_info",
                "create_parking_card",
                "list_assistive_devices",
                "submit_medical_device_aid_request",
                "get_medical_device_aid_request",
                "list_medical_device_aid_requests"
        );
    }

    @Test
    @DisplayName("ignores unknown service names silently")
    void ignoresUnknownServices() {
        List<Services> services = List.of(
                new Services("1", "u100", "Made-Up Service", "خدمة")
        );
        assertThat(svc.deriveTools(services)).containsExactly("get_user_info");
    }

    @Test
    @DisplayName("duplicate services do not produce duplicate tools")
    void deduplicatesTools() {
        List<Services> services = List.of(
                new Services("1", "u100", "Disabled Parking Card", "بطاقة"),
                new Services("2", "u100", "Disabled Parking Card", "بطاقة")
        );
        assertThat(svc.deriveTools(services))
                .containsExactly("get_user_info", "create_parking_card");
    }

    /* ------------------------------------------------------------------ */
    /*  Prompt composition                                                 */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("composes persona + verified-user block, injecting profile fields")
    void composesSystemPrompt() {
        User user = new User("u100", "Ahmad Ali", true, "DISABILITY");
        List<Services> services = List.of(
                new Services("1", "u100", "Disabled Parking Card", "بطاقة صف السيارة")
        );

        String prompt = svc.composeSystemPrompt(user, services);

        assertThat(prompt).startsWith("PERSONA_DIS\n\n");
        assertThat(prompt).contains("- User ID: u100");
        assertThat(prompt).contains("- Name: Ahmad Ali");
        assertThat(prompt).contains("- Disabled: true");
        assertThat(prompt).contains("- Role: DISABILITY");
        assertThat(prompt).contains("- Disabled Parking Card (بطاقة صف السيارة)");
        assertThat(prompt).contains("do NOT ask the user to provide or confirm");
    }

    @Test
    @DisplayName("renders '(none)' when the user has zero services")
    void renderEmptyServices() {
        User user = new User("u999", "Noor", false, "GENERAL");
        String prompt = svc.composeSystemPrompt(user, List.of());
        assertThat(prompt).contains("  - (none)");
    }

    @Test
    @DisplayName("unknown roles fall back to GENERAL template")
    void unknownRoleFallsBack() {
        User user = new User("u1", "Sara", false, "WHAT");
        String prompt = svc.composeSystemPrompt(user, List.of());
        assertThat(prompt).startsWith("PERSONA_GEN\n\n");
    }

    /* ------------------------------------------------------------------ */
    /*  Bundle assembly + error passthrough                                */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("buildBundle returns a complete DTO for an existing user")
    void buildBundleHappyPath() {
        User user = new User("u100", "Ahmad", true, "DISABILITY");
        when(userRepo.findById("u100")).thenReturn(Optional.of(user));
        when(userServiceRepo.findByUserId("u100")).thenReturn(List.of(
                new Services("1", "u100", "Disabled Parking Card", "بطاقة")
        ));

        ChatContextResponse out = svc.buildBundle("u100");

        assertThat(out.userId()).isEqualTo("u100");
        assertThat(out.userName()).isEqualTo("Ahmad");
        assertThat(out.tools()).containsExactly(
                "get_user_info", "create_parking_card"
        );
        assertThat(out.systemPrompt()).startsWith("PERSONA_DIS");
        assertThat(out.systemPrompt()).contains("- User ID: u100");
    }

    @Test
    @DisplayName("buildBundle propagates 404 when user is missing")
    void buildBundleUnknownUser() {
        when(userRepo.findById("u-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> svc.buildBundle("u-missing"))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);
    }
}
