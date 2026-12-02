package py.una.crm.inquiry;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Ownership rule: an agent may use inquiries assigned to them or on a property assigned to them. */
@Component("inquiryAccess")
public class InquiryAccess {

    private final InquiryRepository inquiryRepository;

    public InquiryAccess(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    @Transactional(readOnly = true)
    public boolean canAccess(UUID inquiryId, String email) {
        if (inquiryId == null || email == null) {
            return false;
        }
        return inquiryRepository.findById(inquiryId).map(inquiry -> {
            boolean ownsProperty = inquiry.getProperty().getAgent() != null
                    && inquiry.getProperty().getAgent().getEmail().equalsIgnoreCase(email);
            boolean assigned = inquiry.getAssignedAgent() != null
                    && inquiry.getAssignedAgent().getEmail().equalsIgnoreCase(email);
            return ownsProperty || assigned;
        }).orElse(false);
    }
}
