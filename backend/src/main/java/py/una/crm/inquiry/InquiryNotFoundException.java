package py.una.crm.inquiry;

import java.util.UUID;

public class InquiryNotFoundException extends RuntimeException {

    public InquiryNotFoundException(UUID id) {
        super("Inquiry %s was not found".formatted(id));
    }
}
