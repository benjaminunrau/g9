package py.una.crm.property.dto;

import java.util.UUID;

/** {@code agentId} null un-assigns the property. */
public record AssignAgentRequest(UUID agentId) {
}
