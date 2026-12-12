package ch.m223.quiz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record QuestionFormDTO(

        @NotBlank(message = "Wähl eine Kategorie.")
        String category,

        @NotBlank(message = "Schreib eine Frage.")
        String text,

        @NotNull(message = "Füll alle vier Antworten aus.")
        @Size(min = 4, max = 4,
                message = "Füll alle vier Antworten aus.")
        List<
                @NotBlank(
                        message = "Füll alle vier Antworten aus."
                )
                String> answers,

        @NotBlank(
                message =
                        "Schreib eine der vier Antworten genau gleich ab."
        )
        String correct,

        @NotNull
        Long version
) {
}