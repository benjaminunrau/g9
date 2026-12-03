package py.una.crm.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccountEntity, UUID> {

    Optional<UserAccountEntity> findByEmailIgnoreCase(String email);

    java.util.List<UserAccountEntity> findByRoleOrderByFullNameAsc(UserRole role);

    java.util.List<UserAccountEntity> findByRoleAndActiveTrueOrderByFullNameAsc(UserRole role);
}
