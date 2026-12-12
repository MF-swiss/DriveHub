package ch.m223.quiz.dto;

import java.util.Map;

public record ErrorResponse(int status, String message, Map<String, String> errors) {
}
