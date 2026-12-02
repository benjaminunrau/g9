package py.una.crm.inquiry.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import py.una.crm.inquiry.InquiryStatus;

public record InquiryResponse(
        UUID id,
        UUID propertyId,
        String propertyTitle,
        UUID clientId,
        String clientName,
        UUID assignedAgentId,
        InquiryStatus status,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
