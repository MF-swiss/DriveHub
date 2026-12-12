package ch.m223.quiz.controller;

import ch.m223.quiz.dto.GameDTO;
import ch.m223.quiz.dto.GameFormDTO;
import ch.m223.quiz.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameDTO saveGame(
            @Valid @RequestBody GameFormDTO form,
            Authentication authentication) {

        return gameService.saveGame(
                form,
                authentication.getName()
        );
    }

    @GetMapping("/mine")
    public List<GameDTO> getMyGames(
            Authentication authentication) {

        return gameService.getMyGames(
                authentication.getName()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGame(
            @PathVariable Long id,
            Authentication authentication) {

        gameService.deleteGame(
                id,
                authentication.getName()
        );
    }
}