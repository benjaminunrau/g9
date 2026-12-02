package py.una.crm.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank @Size(max = 120) String fullName,
        @Email @Size(max = 254) String email,
        @Pattern(regexp = "^\\s*$|^[+0-9() .-]{7,40}$") String phone,
        @Size(max = 2000) String notes) {

    public ClientRequest {
        notes = notes == null ? "" : notes;
    }
}
