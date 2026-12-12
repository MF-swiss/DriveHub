package ch.m223.quiz.controller;

import ch.m223.quiz.config.SecurityConfig;
import ch.m223.quiz.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(GameController.class)
@Import(SecurityConfig.class)
class GameControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void deleteGameOfOtherPlayerReturns403() {
        doThrow(new AccessDeniedException("Diese Spielrunde gehört dir nicht."))
                .when(gameService).deleteGame(5L, "lea");

        assertThat(mvc.delete().uri("/api/games/5")
                .with(jwt().jwt(token -> token.subject("lea"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void deleteOwnGameUsesNameFromToken() {
        assertThat(mvc.delete().uri("/api/games/7")
                .with(jwt().jwt(token -> token.subject("lea"))))
                .hasStatus(HttpStatus.NO_CONTENT);

        verify(gameService).deleteGame(7L, "lea");
    }
}