package ch.m223.drivehub.dto;

import java.time.Instant;

public record TripDTO(
        Long id,
        String driver,
        String make,
        String model,
        String licensePlate,
        Instant recordedAt,
        long startMileage,
        long endMileage,
        long distanceKm) {
}
