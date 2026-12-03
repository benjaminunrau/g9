package py.una.crm.user;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import py.una.crm.user.dto.CreateAgentRequest;
import py.una.crm.user.dto.ResetPasswordRequest;
import py.una.crm.user.dto.SetActiveRequest;
import py.una.crm.user.dto.UpdateAgentRequest;
import py.una.crm.user.dto.UserResponse;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Active agents only; used by the property-assignment dropdown. */
    @GetMapping("/agents")
    public List<AgentResponse> findAgents() {
        return userService.findActiveAgents();
    }

    /** Every agent account, active or not; used by the management screen. */
    @GetMapping("/agents/all")
    public List<UserResponse> findAllAgents() {
        return userService.findAllAgents();
    }

    @PostMapping("/agents")
    public ResponseEntity<UserResponse> createAgent(@Valid @RequestBody CreateAgentRequest request) {
        UserResponse created = userService.createAgent(request);
        return ResponseEntity.created(URI.create("/api/users/agents/" + created.id())).body(created);
    }

    @PutMapping("/agents/{id}")
    public UserResponse updateAgent(@PathVariable UUID id, @Valid @RequestBody UpdateAgentRequest request) {
        return userService.updateAgent(id, request);
    }

    @PatchMapping("/agents/{id}/active")
    public UserResponse setActive(@PathVariable UUID id, @Valid @RequestBody SetActiveRequest request) {
        return userService.setActive(id, request.active());
    }

    @PutMapping("/agents/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@PathVariable UUID id, @Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(id, request.password());
    }
}
