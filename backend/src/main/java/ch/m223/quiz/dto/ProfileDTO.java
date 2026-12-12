package ch.m223.quiz.dto;

public record ProfileDTO(
        String username,
        String role,
        int gamesPlayed,
        int bestScore,
        int totalScore
) {
}