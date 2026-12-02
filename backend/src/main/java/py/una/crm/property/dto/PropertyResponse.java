package py.una.crm.property.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import py.una.crm.property.OperationType;
import py.una.crm.property.PropertyStatus;
import py.una.crm.property.PropertyType;

public record PropertyResponse(
        UUID id,
        String title,
        String description,
        PropertyType propertyType,
        OperationType operationType,
        BigDecimal price,
        String currency,
        String city,
        PropertyStatus status,
        UUID agentId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
