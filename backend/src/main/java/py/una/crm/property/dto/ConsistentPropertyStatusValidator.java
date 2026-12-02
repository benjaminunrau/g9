package py.una.crm.property.dto;

import py.una.crm.property.OperationType;
import py.una.crm.property.PropertyStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ConsistentPropertyStatusValidator
        implements ConstraintValidator<ConsistentPropertyStatus, PropertyRequest> {

    @Override
    public boolean isValid(PropertyRequest request, ConstraintValidatorContext context) {
        if (request == null || request.operationType() == null || request.status() == null) {
            return true;
        }
        return switch (request.status()) {
            case AVAILABLE, RESERVED -> true;
            case SOLD -> request.operationType() == OperationType.SALE;
            case RENTED -> request.operationType() == OperationType.RENT;
        };
    }
}
