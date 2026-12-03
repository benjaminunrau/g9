package py.una.crm.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.user.dto.CreateAgentRequest;
import py.una.crm.user.dto.UpdateAgentRequest;

class UserServiceTest {

    private final UserAccountRepository users = mock(UserAccountRepository.class);
    private final OrganizationRepository organizations = mock(OrganizationRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UserService service = new UserService(users, organizations, encoder, mock(EntityManager.class));
    private final OrganizationEntity organization = mock(OrganizationEntity.class);

    private UserAccountEntity account(UserRole role, String email) {
        return new UserAccountEntity(UUID.randomUUID(), organization, "Name", email, "hash", role, true);
    }

    @Test
    void createAgentHashesPasswordNormalizesEmailAndForcesAgentRole() {
        when(organizations.findFirstByOrderByIdAsc()).thenReturn(Optional.of(organization));
        when(users.findByEmailIgnoreCase("new@demo.test")).thenReturn(Optional.empty());
        when(encoder.encode("Password123")).thenReturn("HASHED");
        when(users.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));

        service.createAgent(new CreateAgentRequest(" New ", "  New@Demo.test ", "Password123"));

        ArgumentCaptor<UserAccountEntity> saved = ArgumentCaptor.forClass(UserAccountEntity.class);
        verify(users).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getEmail()).isEqualTo("new@demo.test");
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASHED");
        assertThat(saved.getValue().getRole()).isEqualTo(UserRole.AGENT);
        assertThat(saved.getValue().isActive()).isTrue();
    }

    @Test
    void createAgentRejectsDuplicateEmail() {
        when(users.findByEmailIgnoreCase("taken@demo.test")).thenReturn(Optional.of(account(UserRole.ADMIN, "taken@demo.test")));

        assertThatThrownBy(() -> service.createAgent(new CreateAgentRequest("X", "taken@demo.test", "Password123")))
                .isInstanceOf(EmailAlreadyUsedException.class);
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void updateAllowsKeepingOwnEmailButNotTakingAnothers() {
        UserAccountEntity agent = account(UserRole.AGENT, "a@demo.test");
        UserAccountEntity other = account(UserRole.AGENT, "b@demo.test");
        when(users.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(users.findByEmailIgnoreCase("a@demo.test")).thenReturn(Optional.of(agent));
        when(users.findByEmailIgnoreCase("b@demo.test")).thenReturn(Optional.of(other));

        assertThat(service.updateAgent(agent.getId(), new UpdateAgentRequest("Renamed", "a@demo.test")).fullName())
                .isEqualTo("Renamed");
        assertThatThrownBy(() -> service.updateAgent(agent.getId(), new UpdateAgentRequest("Renamed", "b@demo.test")))
                .isInstanceOf(EmailAlreadyUsedException.class);
    }

    @Test
    void adminAccountsCannotBeManaged() {
        UserAccountEntity admin = account(UserRole.ADMIN, "admin@demo.test");
        when(users.findById(admin.getId())).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.setActive(admin.getId(), false)).isInstanceOf(AgentNotFoundException.class);
        assertThatThrownBy(() -> service.resetPassword(admin.getId(), "Password123")).isInstanceOf(AgentNotFoundException.class);
        assertThat(admin.isActive()).isTrue();
    }

    @Test
    void deactivateAndResetPassword() {
        UserAccountEntity agent = account(UserRole.AGENT, "a@demo.test");
        when(users.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(encoder.encode("NewPassword1")).thenReturn("NEWHASH");

        assertThat(service.setActive(agent.getId(), false).active()).isFalse();
        service.resetPassword(agent.getId(), "NewPassword1");
        assertThat(agent.getPasswordHash()).isEqualTo("NEWHASH");
    }
}
