package py.una.crm.inquiry;

import java.util.List;
import java.util.UUID;

import py.una.crm.client.ClientEntity;
import py.una.crm.client.ClientRepository;
import py.una.crm.client.ClientNotFoundException;
import py.una.crm.inquiry.dto.CreateInquiryRequest;
import py.una.crm.inquiry.dto.InquiryResponse;
import py.una.crm.inquiry.dto.UpdateInquiryStatusRequest;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.property.PropertyEntity;
import py.una.crm.property.PropertyNotFoundException;
import py.una.crm.property.PropertyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final OrganizationRepository organizationRepository;
    private final PropertyRepository propertyRepository;
    private final ClientRepository clientRepository;

    public InquiryService(
            InquiryRepository inquiryRepository,
            OrganizationRepository organizationRepository,
            PropertyRepository propertyRepository,
            ClientRepository clientRepository) {
        this.inquiryRepository = inquiryRepository;
        this.organizationRepository = organizationRepository;
        this.propertyRepository = propertyRepository;
        this.clientRepository = clientRepository;
    }

    public InquiryResponse create(CreateInquiryRequest request) {
        OrganizationEntity organization = organizationRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("The seeded organization is missing"));
        PropertyEntity property = propertyRepository
                .findByIdAndOrganization_Id(request.propertyId(), organization.getId())
                .orElseThrow(() -> new PropertyNotFoundException(request.propertyId()));
        ClientEntity client = clientRepository
                .findByIdAndOrganization_Id(request.clientId(), organization.getId())
                .orElseThrow(() -> new ClientNotFoundException(request.clientId()));

        InquiryEntity inquiry = new InquiryEntity(
                UUID.randomUUID(),
                organization,
                property,
                client,
                InquiryStatus.NEW,
                request.notes().trim());
        return toResponse(inquiryRepository.save(inquiry));
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> findAll() {
        return inquiryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InquiryResponse> findAllVisibleToAgent(String email) {
        return inquiryRepository.findVisibleToAgent(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InquiryResponse findById(UUID id) {
        return toResponse(findEntityById(id));
    }

    public InquiryResponse updateStatus(UUID id, UpdateInquiryStatusRequest request) {
        InquiryEntity inquiry = findEntityById(id);
        inquiry.updateStatus(request.status());
        return toResponse(inquiryRepository.save(inquiry));
    }

    private InquiryEntity findEntityById(UUID id) {
        return inquiryRepository.findById(id).orElseThrow(() -> new InquiryNotFoundException(id));
    }

    private InquiryResponse toResponse(InquiryEntity inquiry) {
        return new InquiryResponse(
                inquiry.getId(),
                inquiry.getProperty().getId(),
                inquiry.getProperty().getTitle(),
                inquiry.getClient().getId(),
                inquiry.getClient().getFullName(),
                inquiry.getAssignedAgent() == null ? null : inquiry.getAssignedAgent().getId(),
                inquiry.getStatus(),
                inquiry.getNotes(),
                inquiry.getCreatedAt(),
                inquiry.getUpdatedAt());
    }
}
