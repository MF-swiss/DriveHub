package ch.m223.drivehub.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingFormDTO(
        @NotNull Long carId,
        @NotNull LocalDateTime scheduledStart,
        @NotNull LocalDateTime scheduledEnd) {
}
