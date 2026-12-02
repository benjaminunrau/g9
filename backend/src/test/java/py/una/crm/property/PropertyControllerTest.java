package py.una.crm.property;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import py.una.crm.common.error.ApiExceptionHandler;
import py.una.crm.common.security.SecurityConfiguration;
import py.una.crm.property.dto.PropertyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.dao.DataIntegrityViolationException;

@WebMvcTest(PropertyController.class)
@Import({SecurityConfiguration.class, ApiExceptionHandler.class})
class PropertyControllerTest {

    private static final UUID PROPERTY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final String VALID_REQUEST = """
            {
              "title": "Casa en Asunción",
              "description": "Casa con patio",
              "propertyType": "HOUSE",
              "operationType": "SALE",
              "price": 850000000.00,
              "currency": "PYG",
              "city": "Asunción",
              "status": "AVAILABLE"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PropertyService propertyService;

    @MockitoBean(name = "propertyAccess")
    private PropertyAccess propertyAccess;

    private PropertyResponse response;

    @BeforeEach
    void setUp() {
        response = new PropertyResponse(
                PROPERTY_ID,
                "Casa en Asunción",
                "Casa con patio",
                PropertyType.HOUSE,
                OperationType.SALE,
                new BigDecimal("850000000.00"),
                "PYG",
                "Asunción",
                PropertyStatus.AVAILABLE,
                null,
                OffsetDateTime.parse("2026-10-30T12:00:00-03:00"),
                OffsetDateTime.parse("2026-10-30T12:00:00-03:00"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createReturnsCreatedResourceAndLocation() throws Exception {
        when(propertyService.create(any())).thenReturn(response);

        mockMvc.perform(jsonRequest(post("/api/properties"), VALID_REQUEST).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/properties/" + PROPERTY_ID))
                .andExpect(jsonPath("$.id").value(PROPERTY_ID.toString()))
                .andExpect(jsonPath("$.currency").value("PYG"));
    }

    @Test
    @WithMockUser(roles = "AGENT")
    void listAndDetailReturnPropertyDtos() throws Exception {
        when(propertyService.findAll()).thenReturn(List.of(response));
        when(propertyService.findById(PROPERTY_ID)).thenReturn(response);

        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(PROPERTY_ID.toString()));

        mockMvc.perform(get("/api/properties/{id}", PROPERTY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Casa en Asunción"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void missingPropertyReturnsUniformNotFoundResponse() throws Exception {
        when(propertyService.findById(PROPERTY_ID))
                .thenThrow(new PropertyNotFoundException(PROPERTY_ID));

        mockMvc.perform(get("/api/properties/{id}", PROPERTY_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/properties/" + PROPERTY_ID));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletingReferencedPropertyReturnsConflict() throws Exception {
        doThrow(new DataIntegrityViolationException("referenced property"))
                .when(propertyService)
                .delete(PROPERTY_ID);

        mockMvc.perform(delete("/api/properties/{id}", PROPERTY_ID).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void propertyRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateReturnsUpdatedProperty() throws Exception {
        when(propertyService.update(eq(PROPERTY_ID), any())).thenReturn(response);

        mockMvc.perform(jsonRequest(put("/api/properties/{id}", PROPERTY_ID), VALID_REQUEST).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteReturnsNoContent() throws Exception {
        doNothing().when(propertyService).delete(PROPERTY_ID);

        mockMvc.perform(delete("/api/properties/{id}", PROPERTY_ID).with(csrf()))
                .andExpect(status().isNoContent());

        verify(propertyService).delete(PROPERTY_ID);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidRequestReturnsUniformFieldErrors() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/properties"), """
                {
                  "title": "",
                  "description": "",
                  "propertyType": "HOUSE",
                  "operationType": "SALE",
                  "price": 0,
                  "currency": "pyg",
                  "city": "",
                  "status": "AVAILABLE"
                }
                """).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists())
                .andExpect(jsonPath("$.fieldErrors.currency").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void priceWithMoreThanTwoFractionDigitsIsRejected() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/properties"), VALID_REQUEST.replace(
                "850000000.00",
                "850000000.001")).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void salePropertyCannotUseRentedStatus() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/properties"), VALID_REQUEST.replace(
                "\"status\": \"AVAILABLE\"",
                "\"status\": \"RENTED\"")).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.request").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unsupportedEnumValueReturnsUniformBadRequest() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/properties"), VALID_REQUEST.replace(
                "\"propertyType\": \"HOUSE\"",
                "\"propertyType\": \"PALACE\"")).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        "Request body is malformed or contains an unsupported value"));
    }

    private MockHttpServletRequestBuilder jsonRequest(
            MockHttpServletRequestBuilder request,
            String body) {
        return request.contentType("application/json").content(body);
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void agentCannotCreateOrDeleteProperties() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/properties"), VALID_REQUEST).with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mockMvc.perform(delete("/api/properties/{id}", PROPERTY_ID).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void agentCannotUpdateUnassignedProperty() throws Exception {
        when(propertyAccess.isAssignedTo(PROPERTY_ID, "agent@demo.test")).thenReturn(false);

        mockMvc.perform(jsonRequest(put("/api/properties/{id}", PROPERTY_ID), VALID_REQUEST).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void agentCanUpdateAssignedProperty() throws Exception {
        when(propertyAccess.isAssignedTo(PROPERTY_ID, "agent@demo.test")).thenReturn(true);
        when(propertyService.update(eq(PROPERTY_ID), any())).thenReturn(response);

        mockMvc.perform(jsonRequest(put("/api/properties/{id}", PROPERTY_ID), VALID_REQUEST).with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "AGENT")
    void agentCannotAssignAgents() throws Exception {
        mockMvc.perform(jsonRequest(put("/api/properties/{id}/agent", PROPERTY_ID), "{\"agentId\":null}")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAssignAgent() throws Exception {
        when(propertyService.assignAgent(eq(PROPERTY_ID), any())).thenReturn(response);

        mockMvc.perform(jsonRequest(put("/api/properties/{id}/agent", PROPERTY_ID),
                        "{\"agentId\":\"30000000-0000-0000-0000-000000000001\"}")
                .with(csrf()))
                .andExpect(status().isOk());
    }
}
