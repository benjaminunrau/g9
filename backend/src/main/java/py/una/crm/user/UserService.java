package py.una.crm.user;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.user.dto.CreateAgentRequest;
import py.una.crm.user.dto.UpdateAgentRequest;
import py.una.crm.user.dto.UserResponse;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserAccountRepository userAccountRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    public UserService(
            UserAccountRepository userAccountRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            EntityManager entityManager) {
        this.userAccountRepository = userAccountRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    public List<AgentResponse> findActiveAgents() {
        return userAccountRepository.findByRoleAndActiveTrueOrderByFullNameAsc(UserRole.AGENT)
                .stream()
                .map(user -> new AgentResponse(user.getId(), user.getFullName(), user.getEmail()))
                .toList();
    }

    /** All agent accounts, including deactivated ones (management view). */
    public List<UserResponse> findAllAgents() {
        return userAccountRepository.findByRoleOrderByFullNameAsc(UserRole.AGENT)
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse createAgent(CreateAgentRequest request) {
        String email = normalize(request.email());
        ensureEmailFree(email, null);
        OrganizationEntity organization = organizationRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("The seeded organization is missing"));
        UserAccountEntity saved = userAccountRepository.saveAndFlush(new UserAccountEntity(
                UUID.randomUUID(),
                organization,
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                UserRole.AGENT,
                true));
        entityManager.refresh(saved); // load database-generated columns (created_at)
        return UserResponse.from(saved);
    }

    @Transactional
    public UserResponse updateAgent(UUID id, UpdateAgentRequest request) {
        UserAccountEntity agent = findAgent(id);
        String email = normalize(request.email());
        ensureEmailFree(email, id);
        agent.updateProfile(request.fullName().trim(), email);
        return UserResponse.from(agent);
    }

    @Transactional
    public UserResponse setActive(UUID id, boolean active) {
        UserAccountEntity agent = findAgent(id);
        agent.setActive(active);
        return UserResponse.from(agent);
    }

    @Transactional
    public void resetPassword(UUID id, String newPassword) {
        findAgent(id).changePasswordHash(passwordEncoder.encode(newPassword));
    }

    // Only AGENT accounts are managed here; ADMIN accounts are never exposed or modified.
    private UserAccountEntity findAgent(UUID id) {
        return userAccountRepository.findById(id)
                .filter(user -> user.getRole() == UserRole.AGENT)
                .orElseThrow(() -> new AgentNotFoundException(id));
    }

    private void ensureEmailFree(String email, UUID ownId) {
        userAccountRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new EmailAlreadyUsedException(email);
                });
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
