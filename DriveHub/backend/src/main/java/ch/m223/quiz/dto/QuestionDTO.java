package ch.m223.quiz.dto;

import java.util.List;

public record QuestionDTO(
        Long id,
        String category,
        String text,
        List<String> answers,
        String correct,
        Long version
) {
}