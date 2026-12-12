package ch.m223.quiz.service;

import ch.m223.quiz.dto.QuestionDTO;
import ch.m223.quiz.dto.QuestionFormDTO;
import ch.m223.quiz.exception.InvalidQuestionException;
import ch.m223.quiz.exception.QuestionChangedException;
import ch.m223.quiz.exception.QuestionInUseException;
import ch.m223.quiz.exception.QuestionNotFoundException;
import ch.m223.quiz.mapper.QuestionMapper;
import ch.m223.quiz.model.Category;
import ch.m223.quiz.model.Question;
import ch.m223.quiz.repository.CategoryRepository;
import ch.m223.quiz.repository.GameAnswerRepository;
import ch.m223.quiz.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CategoryRepository categoryRepository;
    private final GameAnswerRepository gameAnswerRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            CategoryRepository categoryRepository,
            GameAnswerRepository gameAnswerRepository) {

        this.questionRepository = questionRepository;
        this.categoryRepository = categoryRepository;
        this.gameAnswerRepository = gameAnswerRepository;
    }

    public List<QuestionDTO> getAllQuestions(String category) {
        List<Question> questions;

        if (category == null) {
            questions = questionRepository.findAll();
        } else {
            questions = questionRepository.findByCategoryName(category);
        }

        return questions.stream()
                .map(QuestionMapper::toDTO)
                .toList();
    }

    public QuestionDTO getQuestionById(Long id) {
        Question question = findQuestion(id);
        return QuestionMapper.toDTO(question);
    }

    public QuestionDTO createQuestion(QuestionFormDTO form) {
        checkCorrectAnswer(form);

        Category category = findCategory(form.category());

        Question question =
                QuestionMapper.toEntity(form, category);

        Question saved =
                questionRepository.save(question);

        return QuestionMapper.toDTO(saved);
    }

    @Transactional
    public QuestionDTO updateQuestion(
            Long id,
            QuestionFormDTO form) {

        checkCorrectAnswer(form);

        Category category =
                findCategory(form.category());

        Question question =
                findQuestion(id);

        if (!form.version().equals(question.getVersion())) {
            throw new QuestionChangedException();
        }

        question.setCategory(category);
        question.setText(form.text());
        question.setAnswers(form.answers());
        question.setCorrect(form.correct());

        Question saved =
                questionRepository.saveAndFlush(question);

        return QuestionMapper.toDTO(saved);
    }

    public void deleteQuestion(Long id) {
        Question question = findQuestion(id);

        if (gameAnswerRepository.existsByQuestionId(id)) {
            throw new QuestionInUseException(id);
        }

        questionRepository.delete(question);
    }

    private Question findQuestion(Long id) {
        Optional<Question> question =
                questionRepository.findById(id);

        return question.orElseThrow(
                () -> new QuestionNotFoundException(id)
        );
    }

    private void checkCorrectAnswer(
            QuestionFormDTO form) {

        if (!form.answers().contains(form.correct())) {
            throw new InvalidQuestionException(
                    "correct",
                    "Schreib eine der vier Antworten genau gleich ab."
            );
        }
    }

    private Category findCategory(String name) {
        Optional<Category> category =
                categoryRepository.findByName(name);

        return category.orElseThrow(
                () -> new InvalidQuestionException(
                        "category",
                        "Die Kategorie " + name + " gibt es nicht."
                )
        );
    }
}