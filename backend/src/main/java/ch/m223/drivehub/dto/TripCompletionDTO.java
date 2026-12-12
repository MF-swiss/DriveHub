package ch.m223.drivehub.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TripCompletionDTO(
        @NotNull @PositiveOrZero Long startMileage,
        @NotNull @PositiveOrZero Long endMileage) {
}
