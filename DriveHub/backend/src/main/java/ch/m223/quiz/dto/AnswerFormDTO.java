package ch.m223.quiz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnswerFormDTO(
        @NotNull(message = "Gib zu jeder Antwort die Nummer der Frage an.")
        Long questionId,

        @NotBlank(message = "Gib zu jeder Frage die gewählte Antwort an.")
        String chosen) {
}