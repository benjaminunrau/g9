package py.una.crm.client.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ClientResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
