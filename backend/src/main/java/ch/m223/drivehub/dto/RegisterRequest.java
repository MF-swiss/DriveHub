package ch.m223.drivehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Wähl einen Namen mit 3 bis 20 Zeichen.")
        @Size(min = 3, max = 20, message = "Wähl einen Namen mit 3 bis 20 Zeichen.")
        String username,

        @NotNull(message = "Wähl ein Passwort mit 8 bis 64 Zeichen ohne Umlaute.")
        @Pattern(regexp = "\\p{Print}{8,64}", message = "Wähl ein Passwort mit 8 bis 64 Zeichen ohne Umlaute.")
        String password) {
}