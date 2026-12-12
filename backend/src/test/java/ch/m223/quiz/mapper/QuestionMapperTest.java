package ch.m223.quiz.mapper;

import ch.m223.quiz.dto.QuestionDTO;
import ch.m223.quiz.model.Category;
import ch.m223.quiz.model.Question;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QuestionMapperTest {

    @Test
    void toDTOCopiesAllFields() {
        Category category = new Category("Technik");
        Question question = new Question(category, "Welche Sprache versteht jeder Browser?",
                List.of("Java", "JavaScript", "Python", "C#"), "JavaScript");
        ReflectionTestUtils.setField(question, "id", 1L);
        ReflectionTestUtils.setField(question, "version", 0L);

        QuestionDTO dto = QuestionMapper.toDTO(question);

        assertEquals(1L, dto.id());
        assertEquals("Technik", dto.category());
        assertEquals("Welche Sprache versteht jeder Browser?", dto.text());
        assertEquals(List.of("Java", "JavaScript", "Python", "C#"), dto.answers());
        assertEquals("JavaScript", dto.correct());
        assertEquals(0L, dto.version());
    }
}
