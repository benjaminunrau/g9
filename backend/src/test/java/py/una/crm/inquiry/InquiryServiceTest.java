package py.una.crm.inquiry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import py.una.crm.client.ClientEntity;
import py.una.crm.client.ClientNotFoundException;
import py.una.crm.client.ClientRepository;
import py.una.crm.inquiry.dto.CreateInquiryRequest;
import py.una.crm.inquiry.dto.InquiryResponse;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.property.PropertyEntity;
import py.una.crm.property.PropertyNotFoundException;
import py.una.crm.property.PropertyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InquiryServiceTest {

    private static final UUID ORGANIZATION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID PROPERTY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID CLIENT_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");

    @Mock
    private InquiryRepository inquiryRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private OrganizationEntity organization;

    @Mock
    private PropertyEntity property;

    @Mock
    private ClientEntity client;

    private InquiryService inquiryService;

    @BeforeEach
    void setUp() {
        inquiryService = new InquiryService(
                inquiryRepository,
                organizationRepository,
                propertyRepository,
                clientRepository);
    }

    @Test
    void createLinksReferencesWithinSeededOrganizationAndStartsNew() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(organization));
        when(organization.getId()).thenReturn(ORGANIZATION_ID);
        when(propertyRepository.findByIdAndOrganization_Id(PROPERTY_ID, ORGANIZATION_ID))
                .thenReturn(Optional.of(property));
        when(clientRepository.findByIdAndOrganization_Id(CLIENT_ID, ORGANIZATION_ID))
                .thenReturn(Optional.of(client));
        when(property.getId()).thenReturn(PROPERTY_ID);
        when(property.getTitle()).thenReturn("Casa en Asunción");
        when(client.getId()).thenReturn(CLIENT_ID);
        when(client.getFullName()).thenReturn("Ana Benítez");
        when(inquiryRepository.save(any(InquiryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InquiryResponse response = inquiryService.create(
                new CreateInquiryRequest(PROPERTY_ID, CLIENT_ID, "  Consulta inicial  "));

        ArgumentCaptor<InquiryEntity> savedInquiry = ArgumentCaptor.forClass(InquiryEntity.class);
        verify(inquiryRepository).save(savedInquiry.capture());
        assertNotNull(response.id());
        assertEquals(organization, savedInquiry.getValue().getOrganization());
        assertEquals(property, savedInquiry.getValue().getProperty());
        assertEquals(client, savedInquiry.getValue().getClient());
        assertEquals(InquiryStatus.NEW, response.status());
        assertEquals("Consulta inicial", response.notes());
    }

    @Test
    void createRejectsPropertyOutsideSeededOrganization() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(organization));
        when(organization.getId()).thenReturn(ORGANIZATION_ID);
        when(propertyRepository.findByIdAndOrganization_Id(PROPERTY_ID, ORGANIZATION_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                PropertyNotFoundException.class,
                () -> inquiryService.create(new CreateInquiryRequest(PROPERTY_ID, CLIENT_ID, null)));
    }

    @Test
    void createRejectsClientOutsideSeededOrganization() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(organization));
        when(organization.getId()).thenReturn(ORGANIZATION_ID);
        when(propertyRepository.findByIdAndOrganization_Id(PROPERTY_ID, ORGANIZATION_ID))
                .thenReturn(Optional.of(property));
        when(clientRepository.findByIdAndOrganization_Id(CLIENT_ID, ORGANIZATION_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ClientNotFoundException.class,
                () -> inquiryService.create(new CreateInquiryRequest(PROPERTY_ID, CLIENT_ID, null)));
    }
}
