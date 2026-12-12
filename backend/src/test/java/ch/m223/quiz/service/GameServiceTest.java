package ch.m223.quiz.service;

import ch.m223.quiz.dto.AnswerFormDTO;
import ch.m223.quiz.dto.GameDTO;
import ch.m223.quiz.dto.GameFormDTO;
import ch.m223.quiz.model.AppUser;
import ch.m223.quiz.model.Category;
import ch.m223.quiz.model.GameSession;
import ch.m223.quiz.model.Question;
import ch.m223.quiz.model.Role;
import ch.m223.quiz.repository.AppUserRepository;
import ch.m223.quiz.repository.GameAnswerRepository;
import ch.m223.quiz.repository.GameSessionRepository;
import ch.m223.quiz.repository.PlayerStatsRepository;
import ch.m223.quiz.repository.QuestionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameSessionRepository gameSessionRepository;

    @Mock
    private GameAnswerRepository gameAnswerRepository;

    @Mock
    private PlayerStatsRepository playerStatsRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private GameService gameService;

    @Test
    void deleteGameOfOtherPlayerThrows() {

        AppUser noah =
                new AppUser("noah", "x", Role.PLAYER);

        AppUser lea =
                new AppUser("lea", "x", Role.PLAYER);

        when(gameSessionRepository.findForUpdateById(5L))
                .thenReturn(
                        Optional.of(
                                new GameSession(
                                        noah,
                                        Instant.now()
                                )
                        )
                );

        when(appUserRepository.findByUsername("lea"))
                .thenReturn(Optional.of(lea));

        assertThrows(
                AccessDeniedException.class,
                () -> gameService.deleteGame(
                        5L,
                        "lea"
                )
        );

        verify(gameSessionRepository, never())
                .delete(any());
    }

    @Test
    void saveGameCountsScoreOnServer() {
        AppUser lea = new AppUser("lea", "x", Role.PLAYER);
        Question browser = new Question(new Category("Technik"), "Welche Sprache versteht jeder Browser?",
                List.of("Java", "JavaScript", "Python", "C#"), "JavaScript");
        Question hockey = new Question(new Category("Sport"),
                "Wie viele Spieler stehen bei einem Eishockeyteam auf dem Eis?", List.of("5", "6", "7", "11"), "6");
        when(appUserRepository.findByUsername("lea")).thenReturn(Optional.of(lea));
        when(gameSessionRepository.save(any(GameSession.class))).thenAnswer(call -> call.getArgument(0));
        when(questionRepository.findById(1L)).thenReturn(Optional.of(browser));
        when(questionRepository.findById(2L)).thenReturn(Optional.of(hockey));
        GameFormDTO form = new GameFormDTO(List.of(
                new AnswerFormDTO(1L, "JavaScript"),
                new AnswerFormDTO(2L, "11")));

        GameDTO game = gameService.saveGame(form, "lea");

        assertEquals(1, game.score());
        assertEquals(2, game.total());
    }
}