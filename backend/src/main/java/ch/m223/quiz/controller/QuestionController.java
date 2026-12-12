package ch.m223.quiz.controller;

import ch.m223.quiz.dto.QuestionDTO;
import ch.m223.quiz.dto.QuestionFormDTO;
import ch.m223.quiz.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public List<QuestionDTO> getAllQuestions(
            @RequestParam(required = false) String category) {

        return questionService.getAllQuestions(category);
    }

    @GetMapping("/{id}")
    public QuestionDTO getQuestionById(
            @PathVariable Long id) {

        return questionService.getQuestionById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDTO createQuestion(
            @Valid @RequestBody QuestionFormDTO form) {

        return questionService.createQuestion(form);
    }

    @PutMapping("/{id}")
    public QuestionDTO updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionFormDTO form) {

        return questionService.updateQuestion(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(
            @PathVariable Long id) {

        questionService.deleteQuestion(id);
    }
}