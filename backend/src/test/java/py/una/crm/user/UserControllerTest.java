package py.una.crm.user;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import py.una.crm.common.error.ApiExceptionHandler;
import py.una.crm.common.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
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
}
