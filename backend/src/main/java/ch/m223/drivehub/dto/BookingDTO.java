package ch.m223.drivehub.dto;

import java.time.LocalDateTime;

public record BookingDTO(
        Long id,
        String driver,
        CarDTO car,
        LocalDateTime scheduledStart,
        LocalDateTime scheduledEnd,
        String status) {
}
