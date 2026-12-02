package py.una.crm.inquiry.dto;

import py.una.crm.inquiry.InquiryStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateInquiryStatusRequest(@NotNull InquiryStatus status) {
}
