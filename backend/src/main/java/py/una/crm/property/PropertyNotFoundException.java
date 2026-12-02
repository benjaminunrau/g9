package py.una.crm.property;

import java.util.UUID;

public class PropertyNotFoundException extends RuntimeException {

    public PropertyNotFoundException(UUID id) {
        super("Property %s was not found".formatted(id));
    }
}
