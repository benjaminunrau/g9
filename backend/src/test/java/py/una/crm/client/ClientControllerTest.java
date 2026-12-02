package py.una.crm.client;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import py.una.crm.common.error.ApiExceptionHandler;
import py.una.crm.common.security.SecurityConfiguration;
import py.una.crm.client.dto.ClientResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ClientController.class)
@Import({SecurityConfiguration.class, ApiExceptionHandler.class})
class ClientControllerTest {

    private static final UUID CLIENT_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final String VALID_REQUEST = """
            {
              "fullName": "Ana Benítez",
              "email": "ana@example.com",
              "phone": "+595 981 123456",
              "notes": "Busca una casa familiar"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientService clientService;

    private ClientResponse response;

    @BeforeEach
    void setUp() {
        OffsetDateTime timestamp = OffsetDateTime.parse("2026-10-30T12:00:00-03:00");
        response = new ClientResponse(
                CLIENT_ID,
                "Ana Benítez",
                "ana@example.com",
                "+595 981 123456",
                "Busca una casa familiar",
                timestamp,
                timestamp);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createReturnsCreatedResourceAndLocation() throws Exception {
        when(clientService.create(any())).thenReturn(response);

        mockMvc.perform(jsonRequest(post("/api/clients"), VALID_REQUEST).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/clients/" + CLIENT_ID))
                .andExpect(jsonPath("$.id").value(CLIENT_ID.toString()))
                .andExpect(jsonPath("$.email").value("ana@example.com"));
    }

    @Test
    @WithMockUser(roles = "AGENT")
    void listAndDetailReturnClientDtos() throws Exception {
        when(clientService.findAll()).thenReturn(List.of(response));
        when(clientService.findById(CLIENT_ID)).thenReturn(response);

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(CLIENT_ID.toString()));

        mockMvc.perform(get("/api/clients/{id}", CLIENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Benítez"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateReturnsUpdatedClient() throws Exception {
        when(clientService.update(eq(CLIENT_ID), any())).thenReturn(response);

        mockMvc.perform(jsonRequest(put("/api/clients/{id}", CLIENT_ID), VALID_REQUEST).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Benítez"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteReturnsNoContent() throws Exception {
        doNothing().when(clientService).delete(CLIENT_ID);

        mockMvc.perform(delete("/api/clients/{id}", CLIENT_ID).with(csrf()))
                .andExpect(status().isNoContent());

        verify(clientService).delete(CLIENT_ID);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void missingClientReturnsUniformNotFoundResponse() throws Exception {
        when(clientService.findById(CLIENT_ID)).thenThrow(new ClientNotFoundException(CLIENT_ID));

        mockMvc.perform(get("/api/clients/{id}", CLIENT_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidClientFieldsReturnUniformValidationResponse() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/clients"), """
                {
                  "fullName": "",
                  "email": "not-an-email",
                  "phone": "abc",
                  "notes": ""
                }
                """).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.phone").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletingReferencedClientReturnsConflict() throws Exception {
        doThrow(new DataIntegrityViolationException("referenced client"))
                .when(clientService)
                .delete(CLIENT_ID);

        mockMvc.perform(delete("/api/clients/{id}", CLIENT_ID).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void clientRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder jsonRequest(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
            String body) {
        return request.contentType("application/json").content(body);
    }

    @Test
    @WithMockUser(roles = "AGENT")
    void agentCannotDeleteClient() throws Exception {
        mockMvc.perform(delete("/api/clients/{id}", java.util.UUID.randomUUID()).with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
