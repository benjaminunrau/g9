package py.una.crm.client;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {

    List<ClientEntity> findAllByOrderByCreatedAtDesc();

    Optional<ClientEntity> findByIdAndOrganization_Id(UUID id, UUID organizationId);
}
