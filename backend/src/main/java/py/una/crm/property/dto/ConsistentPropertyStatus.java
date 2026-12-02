package py.una.crm.property.dto;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = ConsistentPropertyStatusValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ConsistentPropertyStatus {

    String message() default "Sold properties must be for sale and rented properties must be for rent";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
