package ch.m223.quiz.dto;

import java.time.Instant;

public record GameDTO(Long id, Instant playedAt, int score, int total) {
}