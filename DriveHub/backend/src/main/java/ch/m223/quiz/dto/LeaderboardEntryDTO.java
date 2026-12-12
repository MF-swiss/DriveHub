package ch.m223.quiz.dto;

public record LeaderboardEntryDTO(
        String username,
        int bestScore,
        int gamesPlayed
) {
}