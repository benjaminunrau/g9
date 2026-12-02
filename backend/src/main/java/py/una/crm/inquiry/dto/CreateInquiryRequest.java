package py.una.crm.inquiry.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateInquiryRequest(
        @NotNull UUID propertyId,
        @NotNull UUID clientId,
        @Size(max = 2000) String notes) {

    public CreateInquiryRequest {
        notes = notes == null ? "" : notes;
    }
}
