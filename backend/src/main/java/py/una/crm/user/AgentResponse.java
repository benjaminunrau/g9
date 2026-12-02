package py.una.crm.user;

import java.util.UUID;

public record AgentResponse(UUID id, String fullName, String email) {
}
