package ch.m223.quiz.repository;

import ch.m223.quiz.model.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

import java.util.List;

public interface GameSessionRepository
        extends JpaRepository<GameSession, Long> {

    List<GameSession> findByPlayerUsernameOrderByPlayedAtDesc(
        String username);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        Optional<GameSession> findForUpdateById(Long id);
}
