package py.una.crm.property;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.property.dto.PropertyRequest;
import py.una.crm.property.dto.PropertyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private py.una.crm.user.UserAccountRepository userAccountRepository;

    @Mock
    private OrganizationEntity organization;

    private PropertyService propertyService;

    @BeforeEach
    void setUp() {
        propertyService = new PropertyService(propertyRepository, organizationRepository, userAccountRepository);
    }

    @Test
    void createUsesSeededOrganizationAndReturnsSavedProperty() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(organization));
        when(propertyRepository.save(any(PropertyEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PropertyRequest request = new PropertyRequest(
                "Casa en Asunción",
                "Casa con patio",
                PropertyType.HOUSE,
                OperationType.SALE,
                new BigDecimal("850000000.00"),
                "PYG",
                "Asunción",
                PropertyStatus.AVAILABLE);

        PropertyResponse response = propertyService.create(request);

        ArgumentCaptor<PropertyEntity> savedProperty = ArgumentCaptor.forClass(PropertyEntity.class);
        verify(propertyRepository).save(savedProperty.capture());
        assertNotNull(response.id());
        assertEquals(organization, savedProperty.getValue().getOrganization());
        assertEquals("Casa en Asunción", response.title());
        assertEquals(new BigDecimal("850000000.00"), response.price());
    }

    @Test
    void createFailsExplicitlyWhenSeededOrganizationIsMissing() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());

        PropertyRequest request = new PropertyRequest(
                "Casa en Asunción",
                "Casa con patio",
                PropertyType.HOUSE,
                OperationType.SALE,
                new BigDecimal("850000000.00"),
                "PYG",
                "Asunción",
                PropertyStatus.AVAILABLE);

        assertThrows(
                IllegalStateException.class,
                () -> propertyService.create(request));
    }

    @Test
    void assignAgentRejectsAdminAccountsAsAgents() {
        java.util.UUID propertyId = java.util.UUID.randomUUID();
        java.util.UUID adminId = java.util.UUID.randomUUID();
        PropertyEntity property = org.mockito.Mockito.mock(PropertyEntity.class);
        py.una.crm.user.UserAccountEntity admin = org.mockito.Mockito.mock(py.una.crm.user.UserAccountEntity.class);
        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));
        when(userAccountRepository.findById(adminId)).thenReturn(Optional.of(admin));
        when(admin.getRole()).thenReturn(py.una.crm.user.UserRole.ADMIN);

        assertThrows(py.una.crm.user.AgentNotFoundException.class,
                () -> propertyService.assignAgent(propertyId, new py.una.crm.property.dto.AssignAgentRequest(adminId)));
    }
}
