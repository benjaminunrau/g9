package py.una.crm.property;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyRepository extends JpaRepository<PropertyEntity, UUID> {

    List<PropertyEntity> findAllByOrderByCreatedAtDesc();

    Optional<PropertyEntity> findByIdAndOrganization_Id(UUID id, UUID organizationId);
}
