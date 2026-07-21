package antifraud.user.dto;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(@NotBlank String username, @NotBlank String role) {
}
