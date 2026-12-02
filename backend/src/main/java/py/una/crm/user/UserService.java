package py.una.crm.user;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserAccountRepository userAccountRepository;

    public UserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public List<AgentResponse> findActiveAgents() {
        return userAccountRepository.findByRoleAndActiveTrueOrderByFullNameAsc(UserRole.AGENT)
                .stream()
                .map(user -> new AgentResponse(user.getId(), user.getFullName(), user.getEmail()))
                .toList();
    }
}
