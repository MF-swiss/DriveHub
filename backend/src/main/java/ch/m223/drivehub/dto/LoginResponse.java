package ch.m223.drivehub.dto;

public record LoginResponse(String token, String username, String role) {
}