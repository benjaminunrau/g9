package py.una.crm.user.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import py.una.crm.user.UserAccountEntity;
import py.una.crm.user.UserRole;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        UserRole role,
        boolean active,
        OffsetDateTime createdAt) {

    public static UserResponse from(UserAccountEntity user) {
        return new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isActive(), user.getCreatedAt());
    }
}
