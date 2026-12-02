package py.una.crm.user;

import java.util.UUID;

public class AgentNotFoundException extends RuntimeException {

    public AgentNotFoundException(UUID id) {
        super("Active agent %s was not found".formatted(id));
    }
}
