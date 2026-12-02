package py.una.crm.property.dto;

import java.math.BigDecimal;

import py.una.crm.property.OperationType;
import py.una.crm.property.PropertyStatus;
import py.una.crm.property.PropertyType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@ConsistentPropertyStatus
public record PropertyRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull PropertyType propertyType,
        @NotNull OperationType operationType,
        @NotNull
                @DecimalMin(value = "0.01")
                @DecimalMax(value = "999999999999.99")
                @Digits(integer = 12, fraction = 2)
                BigDecimal price,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotBlank @Size(max = 100) String city,
        @NotNull PropertyStatus status) {
}
