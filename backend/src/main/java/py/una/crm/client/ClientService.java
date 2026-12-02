package py.una.crm.client;

import java.util.List;
import java.util.UUID;

import py.una.crm.client.dto.ClientRequest;
import py.una.crm.client.dto.ClientResponse;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final OrganizationRepository organizationRepository;

    public ClientService(
            ClientRepository clientRepository,
            OrganizationRepository organizationRepository) {
        this.clientRepository = clientRepository;
        this.organizationRepository = organizationRepository;
    }

    public ClientResponse create(ClientRequest request) {
        OrganizationEntity organization = organizationRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("The seeded organization is missing"));
        ClientEntity client = new ClientEntity(
                UUID.randomUUID(),
                organization,
                request.fullName().trim(),
                normalizeOptional(request.email()),
                normalizeOptional(request.phone()),
                request.notes().trim());
        return toResponse(clientRepository.save(client));
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(UUID id) {
        return toResponse(findEntityById(id));
    }

    public ClientResponse update(UUID id, ClientRequest request) {
        ClientEntity client = findEntityById(id);
        client.update(
                request.fullName().trim(),
                normalizeOptional(request.email()),
                normalizeOptional(request.phone()),
                request.notes().trim());
        return toResponse(clientRepository.save(client));
    }

    public void delete(UUID id) {
        clientRepository.delete(findEntityById(id));
    }

    private ClientEntity findEntityById(UUID id) {
        return clientRepository.findById(id).orElseThrow(() -> new ClientNotFoundException(id));
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private ClientResponse toResponse(ClientEntity client) {
        return new ClientResponse(
                client.getId(),
                client.getFullName(),
                client.getEmail(),
                client.getPhone(),
                client.getNotes(),
                client.getCreatedAt(),
                client.getUpdatedAt());
    }
}
