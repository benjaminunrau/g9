package py.una.crm.property;

import java.util.List;
import java.util.UUID;

import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.property.dto.AssignAgentRequest;
import py.una.crm.property.dto.PropertyRequest;
import py.una.crm.property.dto.PropertyResponse;
import py.una.crm.user.AgentNotFoundException;
import py.una.crm.user.UserAccountEntity;
import py.una.crm.user.UserAccountRepository;
import py.una.crm.user.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final OrganizationRepository organizationRepository;
    private final UserAccountRepository userAccountRepository;

    public PropertyService(
            PropertyRepository propertyRepository,
            OrganizationRepository organizationRepository,
            UserAccountRepository userAccountRepository) {
        this.propertyRepository = propertyRepository;
        this.organizationRepository = organizationRepository;
        this.userAccountRepository = userAccountRepository;
    }

    public PropertyResponse create(PropertyRequest request) {
        OrganizationEntity organization = organizationRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("The seeded organization is missing"));

        PropertyEntity property = new PropertyEntity(
                UUID.randomUUID(),
                organization,
                request.propertyType(),
                request.operationType(),
                request.price(),
                request.currency(),
                request.city(),
                request.title(),
                request.description(),
                request.status());
        return toResponse(propertyRepository.save(property));
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> findAll() {
        return propertyRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse findById(UUID id) {
        return toResponse(findEntityById(id));
    }

    public PropertyResponse update(UUID id, PropertyRequest request) {
        PropertyEntity property = findEntityById(id);
        property.update(
                request.propertyType(),
                request.operationType(),
                request.price(),
                request.currency(),
                request.city(),
                request.title(),
                request.description(),
                request.status());
        return toResponse(propertyRepository.save(property));
    }

    public PropertyResponse assignAgent(UUID id, AssignAgentRequest request) {
        PropertyEntity property = findEntityById(id);
        UserAccountEntity agent = null;
        if (request.agentId() != null) {
            agent = userAccountRepository.findById(request.agentId())
                    .filter(user -> user.getRole() == UserRole.AGENT && user.isActive())
                    .filter(user -> user.getOrganization().getId().equals(property.getOrganization().getId()))
                    .orElseThrow(() -> new AgentNotFoundException(request.agentId()));
        }
        property.assignAgent(agent);
        return toResponse(propertyRepository.save(property));
    }

    public void delete(UUID id) {
        propertyRepository.delete(findEntityById(id));
    }

    private PropertyEntity findEntityById(UUID id) {
        return propertyRepository.findById(id).orElseThrow(() -> new PropertyNotFoundException(id));
    }

    private PropertyResponse toResponse(PropertyEntity property) {
        return new PropertyResponse(
                property.getId(),
                property.getTitle(),
                property.getDescription(),
                property.getPropertyType(),
                property.getOperationType(),
                property.getPrice(),
                property.getCurrency(),
                property.getCity(),
                property.getStatus(),
                property.getAgent() == null ? null : property.getAgent().getId(),
                property.getCreatedAt(),
                property.getUpdatedAt());
    }
}
