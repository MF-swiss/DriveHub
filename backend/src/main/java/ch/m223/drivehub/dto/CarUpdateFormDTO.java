package ch.m223.drivehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CarUpdateFormDTO(
        @NotBlank String make,
        @NotBlank String model,
        @NotBlank String licensePlate,
        @PositiveOrZero long mileage,
        @NotNull Long version) {
}
