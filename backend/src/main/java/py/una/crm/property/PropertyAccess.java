package py.una.crm.property;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Ownership rule used in {@code @PreAuthorize}: a property is editable by the agent assigned to it. */
@Component("propertyAccess")
public class PropertyAccess {

    private final PropertyRepository propertyRepository;

    public PropertyAccess(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Transactional(readOnly = true)
    public boolean isAssignedTo(UUID propertyId, String email) {
        if (propertyId == null || email == null) {
            return false;
        }
        return propertyRepository.findById(propertyId)
                .map(PropertyEntity::getAgent)
                .map(agent -> agent.getEmail().equalsIgnoreCase(email))
                .orElse(false);
    }
}
