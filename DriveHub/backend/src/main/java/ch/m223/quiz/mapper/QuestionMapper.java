package ch.m223.quiz.mapper;

import ch.m223.quiz.dto.QuestionDTO;
import ch.m223.quiz.dto.QuestionFormDTO;
import ch.m223.quiz.model.Category;
import ch.m223.quiz.model.Question;

public class QuestionMapper {

    private QuestionMapper() {
    }

    public static QuestionDTO toDTO(Question question) {
        return new QuestionDTO(
                question.getId(),
                question.getCategory().getName(),
                question.getText(),
                question.getAnswers(),
                question.getCorrect(),
                question.getVersion()
        );
    }

    public static Question toEntity(QuestionFormDTO form, Category category) {
        return new Question(category, form.text(), form.answers(), form.correct());
    }
}
