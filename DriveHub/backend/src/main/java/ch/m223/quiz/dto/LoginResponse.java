package ch.m223.quiz.dto;

public record LoginResponse(String token, String username, String role) {
}