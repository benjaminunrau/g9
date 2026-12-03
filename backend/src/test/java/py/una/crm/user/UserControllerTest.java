package py.una.crm.user;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import py.una.crm.common.error.ApiExceptionHandler;
import py.una.crm.common.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import py.una.crm.user.dto.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import({SecurityConfiguration.class, ApiExceptionHandler.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminListsAgents() throws Exception {
        when(userService.findActiveAgents())
                .thenReturn(List.of(new AgentResponse(UUID.randomUUID(), "Demo Agent", "agent@demo.test")));

        mockMvc.perform(get("/api/users/agents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Demo Agent"));
    }

    @Test
    @WithMockUser(roles = "AGENT")
    void agentCannotListAgents() throws Exception {
        mockMvc.perform(get("/api/users/agents")).andExpect(status().isForbidden());
    }

    @Test
    void anonymousIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users/agents")).andExpect(status().isUnauthorized());
    }

    private static final String NEW_AGENT = """
            {"fullName":"Nuevo Agente","email":"nuevo@demo.test","password":"Password123"}""";

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCreatesAgent() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.createAgent(any())).thenReturn(
                new UserResponse(id, "Nuevo Agente", "nuevo@demo.test", UserRole.AGENT, true, OffsetDateTime.now()));

        mockMvc.perform(post("/api/users/agents").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_AGENT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("AGENT"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAgentRejectsShortPasswordAndBadEmail() throws Exception {
        mockMvc.perform(post("/api/users/agents").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"X\",\"email\":\"nope\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateEmailIsConflict() throws Exception {
        when(userService.createAgent(any())).thenThrow(new EmailAlreadyUsedException("nuevo@demo.test"));

        mockMvc.perform(post("/api/users/agents").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_AGENT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unknownAgentIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.setActive(id, false)).thenThrow(new AgentNotFoundException(id));

        mockMvc.perform(patch("/api/users/agents/" + id + "/active").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminResetsPassword() throws Exception {
        mockMvc.perform(put("/api/users/agents/" + UUID.randomUUID() + "/password").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"NewPassword1\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "AGENT")
    void agentCannotManageAgents() throws Exception {
        mockMvc.perform(get("/api/users/agents/all")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/users/agents").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_AGENT))
                .andExpect(status().isForbidden());
    }
}
