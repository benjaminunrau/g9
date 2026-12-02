package py.una.crm.client;

import java.util.UUID;

public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(UUID id) {
        super("Client %s was not found".formatted(id));
    }
}
