package py.una.crm.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import py.una.crm.client.dto.ClientRequest;
import py.una.crm.client.dto.ClientResponse;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationEntity organization;

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        clientService = new ClientService(clientRepository, organizationRepository);
    }

    @Test
    void createUsesSeededOrganizationAndNormalizesOptionalContactFields() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(organization));
        when(clientRepository.save(any(ClientEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ClientRequest request = new ClientRequest("  Ana Benítez  ", " ana@example.com ", "  ", null);

        ClientResponse response = clientService.create(request);

        ArgumentCaptor<ClientEntity> savedClient = ArgumentCaptor.forClass(ClientEntity.class);
        verify(clientRepository).save(savedClient.capture());
        assertNotNull(response.id());
        assertEquals(organization, savedClient.getValue().getOrganization());
        assertEquals("Ana Benítez", response.fullName());
        assertEquals("ana@example.com", response.email());
        assertNull(response.phone());
        assertEquals("", response.notes());
    }

    @Test
    void createFailsExplicitlyWhenSeededOrganizationIsMissing() {
        when(organizationRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> clientService.create(new ClientRequest("Ana Benítez", null, null, null)));
    }
}
