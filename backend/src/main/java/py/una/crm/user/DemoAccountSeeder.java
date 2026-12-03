package py.una.crm.user;

import java.util.UUID;
import java.util.Locale;

import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@org.springframework.core.annotation.Order(1)
public class DemoAccountSeeder implements ApplicationRunner {

    private final UserAccountRepository userAccountRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String agentEmail;
    private final String agentPassword;

    public DemoAccountSeeder(
            UserAccountRepository userAccountRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo-users.admin-email:}") String adminEmail,
            @Value("${app.demo-users.admin-password:}") String adminPassword,
            @Value("${app.demo-users.agent-email:}") String agentEmail,
            @Value("${app.demo-users.agent-password:}") String agentPassword) {
        this.userAccountRepository = userAccountRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.agentEmail = agentEmail;
        this.agentPassword = agentPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        validateCredentials("ADMIN", adminEmail, adminPassword);
        validateCredentials("AGENT", agentEmail, agentPassword);

        if (!StringUtils.hasText(adminEmail) && !StringUtils.hasText(agentEmail)) {
            return;
        }

        OrganizationEntity organization = organizationRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("The seeded organization is missing"));
        seed(organization, adminEmail, adminPassword, "Demo Administrator", UserRole.ADMIN);
        seed(organization, agentEmail, agentPassword, "Demo Agent", UserRole.AGENT);
    }

    private void validateCredentials(String role, String email, String password) {
        if (StringUtils.hasText(email) != StringUtils.hasText(password)) {
            throw new IllegalStateException(
                    "Both demo " + role + " email and password must be configured together");
        }
    }

    private void seed(
            OrganizationEntity organization,
            String email,
            String password,
            String fullName,
            UserRole role) {
        if (!StringUtils.hasText(email)) {
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userAccountRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            return;
        }

        userAccountRepository.save(new UserAccountEntity(
                UUID.randomUUID(),
                organization,
                fullName,
                normalizedEmail,
                passwordEncoder.encode(password),
                role,
                true));
    }
}
