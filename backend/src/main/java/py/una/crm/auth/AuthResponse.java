package py.una.crm.auth;

import java.util.UUID;

import py.una.crm.user.UserRole;

public record AuthResponse(
        UUID id,
        String fullName,
        String email,
        UserRole role) {
}
