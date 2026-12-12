package ch.m223.quiz.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record GameFormDTO(
        @NotEmpty(message = "Ein Spiel braucht mindestens eine Antwort.")
        List<@Valid AnswerFormDTO> answers) {
}