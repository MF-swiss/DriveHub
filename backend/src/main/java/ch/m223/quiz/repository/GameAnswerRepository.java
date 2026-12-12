package ch.m223.quiz.repository;

import ch.m223.quiz.model.GameAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameAnswerRepository
        extends JpaRepository<GameAnswer, Long> {

    boolean existsByQuestionId(Long questionId);
}