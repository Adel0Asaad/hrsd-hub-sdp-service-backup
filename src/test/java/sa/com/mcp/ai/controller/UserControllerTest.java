package sa.com.mcp.ai.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import sa.com.mcp.ai.dto.ChatContextResponse;
import sa.com.mcp.ai.model.Services;
import sa.com.mcp.ai.model.User;
import sa.com.mcp.ai.service.AuthenticationService;
import sa.com.mcp.ai.service.ChatContextService;
import sa.com.mcp.ai.service.UserService;
import sa.com.mcp.ai.service.UserServicesService;

/**
 * MockMvc tests for {@link UserController}. Every collaborator is
 * replaced with a Mockito stub so the tests exercise only the web layer
 * (routing, JSON serialization, and 404 propagation).
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private UserService userService;
    @MockitoBean private UserServicesService userServicesService;
    @MockitoBean private ChatContextService chatContextService;
    @MockitoBean private AuthenticationService authenticationService;

    /* ------------------------------------------------------------------ */
    /*  GET /api/users/{id}                                                */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("GET /api/users/{id} returns the profile")
    void getProfile() throws Exception {
        when(userService.getRequired("u100"))
                .thenReturn(new User("u100", "Ahmad", true, "DISABILITY"));

        mvc.perform(get("/api/users/u100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("u100"))
                .andExpect(jsonPath("$.name").value("Ahmad"))
                .andExpect(jsonPath("$.disabled").value(true))
                .andExpect(jsonPath("$.role").value("DISABILITY"));
    }

    @Test
    @DisplayName("GET /api/users/{id} returns 404 when user is missing")
    void getProfileNotFound() throws Exception {
        when(userService.getRequired(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "nope"));

        mvc.perform(get("/api/users/u-missing"))
                .andExpect(status().isNotFound());
    }

    /* ------------------------------------------------------------------ */
    /*  GET /api/users/{id}/services                                       */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("GET /api/users/{id}/services returns the list")
    void getServicesOk() throws Exception {
        when(userServicesService.getUserServicesByUserId("u100"))
                .thenReturn(List.of(
                        new Services("1", "u100", "Disabled Parking Card", "بطاقة")
                ));

        mvc.perform(get("/api/users/u100/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.services[0].nameEn").value("Disabled Parking Card"));
    }

    /* ------------------------------------------------------------------ */
    /*  GET /api/users/{id}/chat-context                                   */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("GET /api/users/{id}/chat-context returns the composed bundle")
    void getChatContextOk() throws Exception {
        when(chatContextService.buildBundle("u100"))
                .thenReturn(new ChatContextResponse(
                        "u100",
                        "Ahmad",
                        "PERSONA_DIS\n\n## Verified User Context\n- User ID: u100",
                        List.of("get_user_info", "create_parking_card")
                ));

        mvc.perform(get("/api/users/u100/chat-context"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("u100"))
                .andExpect(jsonPath("$.userName").value("Ahmad"))
                .andExpect(jsonPath("$.systemPrompt").value(
                        org.hamcrest.Matchers.containsString("Verified User Context")))
                .andExpect(jsonPath("$.tools", org.hamcrest.Matchers.hasSize(2)))
                .andExpect(jsonPath("$.tools[0]").value("get_user_info"))
                .andExpect(jsonPath("$.tools[1]").value("create_parking_card"));
    }

    @Test
    @DisplayName("GET /api/users/{id}/chat-context surfaces 404 from the service")
    void getChatContextNotFound() throws Exception {
        when(chatContextService.buildBundle("u-missing"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "nope"));

        mvc.perform(get("/api/users/u-missing/chat-context"))
                .andExpect(status().isNotFound());
    }
}
