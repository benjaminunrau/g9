package py.una.crm.inquiry;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import py.una.crm.common.error.ApiExceptionHandler;
import py.una.crm.common.security.SecurityConfiguration;
import py.una.crm.inquiry.dto.InquiryResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InquiryController.class)
@Import({SecurityConfiguration.class, ApiExceptionHandler.class})
class InquiryControllerTest {

    private static final UUID INQUIRY_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private static final UUID PROPERTY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID CLIENT_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final String CREATE_REQUEST = """
            {
              "propertyId": "10000000-0000-0000-0000-000000000001",
              "clientId": "20000000-0000-0000-0000-000000000001",
              "notes": "Consulta inicial"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InquiryService inquiryService;

    @MockitoBean(name = "inquiryAccess")
    private InquiryAccess inquiryAccess;

    @MockitoBean(name = "propertyAccess")
    private py.una.crm.property.PropertyAccess propertyAccess;

    private InquiryResponse response;

    @BeforeEach
    void setUp() {
        OffsetDateTime timestamp = OffsetDateTime.parse("2026-10-30T12:00:00-03:00");
        response = new InquiryResponse(
                INQUIRY_ID,
                PROPERTY_ID,
                "Casa en Asunción",
                CLIENT_ID,
                "Ana Benítez",
                null,
                InquiryStatus.NEW,
                "Consulta inicial",
                timestamp,
                timestamp);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createReturnsCreatedInquiry() throws Exception {
        when(inquiryService.create(any())).thenReturn(response);

        mockMvc.perform(jsonRequest(post("/api/inquiries"), CREATE_REQUEST).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/inquiries/" + INQUIRY_ID))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.propertyTitle").value("Casa en Asunción"))
                .andExpect(jsonPath("$.clientName").value("Ana Benítez"));
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void listAndDetailReturnInquiryDtos() throws Exception {
        when(inquiryService.findAllVisibleToAgent("agent@demo.test")).thenReturn(List.of(response));
        when(inquiryService.findById(INQUIRY_ID)).thenReturn(response);
        when(inquiryAccess.canAccess(INQUIRY_ID, "agent@demo.test")).thenReturn(true);

        mockMvc.perform(get("/api/inquiries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(INQUIRY_ID.toString()));

        mockMvc.perform(get("/api/inquiries/{id}", INQUIRY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(CLIENT_ID.toString()));
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void updateStatusReturnsUpdatedInquiry() throws Exception {
        when(inquiryAccess.canAccess(INQUIRY_ID, "agent@demo.test")).thenReturn(true);
        InquiryResponse updated = new InquiryResponse(
                response.id(),
                response.propertyId(),
                response.propertyTitle(),
                response.clientId(),
                response.clientName(),
                response.assignedAgentId(),
                InquiryStatus.CONTACTED,
                response.notes(),
                response.createdAt(),
                response.updatedAt());
        when(inquiryService.updateStatus(eq(INQUIRY_ID), any())).thenReturn(updated);

        mockMvc.perform(jsonRequest(
                        patch("/api/inquiries/{id}/status", INQUIRY_ID),
                        "{\"status\":\"CONTACTED\"}")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONTACTED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void missingRequiredRelationshipIdsReturnValidationErrors() throws Exception {
        mockMvc.perform(jsonRequest(post("/api/inquiries"), "{\"notes\":\"Missing references\"}")
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.propertyId").exists())
                .andExpect(jsonPath("$.fieldErrors.clientId").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void unknownStatusReturnsUniformBadRequest() throws Exception {
        mockMvc.perform(jsonRequest(
                        patch("/api/inquiries/{id}/status", INQUIRY_ID),
                        "{\"status\":\"IGNORED\"}")
                .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void inquiryRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/inquiries"))
                .andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder jsonRequest(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
            String body) {
        return request.contentType("application/json").content(body);
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void agentCannotAccessForeignInquiry() throws Exception {
        when(inquiryAccess.canAccess(INQUIRY_ID, "agent@demo.test")).thenReturn(false);

        mockMvc.perform(get("/api/inquiries/{id}", INQUIRY_ID))
                .andExpect(status().isForbidden());
        mockMvc.perform(jsonRequest(
                        patch("/api/inquiries/{id}/status", INQUIRY_ID),
                        "{\"status\":\"CLOSED\"}")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "agent@demo.test", roles = "AGENT")
    void agentCannotCreateInquiryForForeignProperty() throws Exception {
        when(propertyAccess.isAssignedTo(PROPERTY_ID, "agent@demo.test")).thenReturn(false);

        mockMvc.perform(jsonRequest(post("/api/inquiries"), CREATE_REQUEST).with(csrf()))
                .andExpect(status().isForbidden());
    }
}
