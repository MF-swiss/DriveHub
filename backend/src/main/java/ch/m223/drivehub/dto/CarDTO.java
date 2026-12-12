package ch.m223.drivehub.dto;

public record CarDTO(Long id, String make, String model, String licensePlate, long mileage, boolean active,
                     Long version) {
}
