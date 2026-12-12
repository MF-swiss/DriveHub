package ch.m223.quiz.controller;

import ch.m223.quiz.dto.LeaderboardEntryDTO;
import ch.m223.quiz.service.GameService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final GameService gameService;

    public LeaderboardController(
            GameService gameService) {

        this.gameService = gameService;
    }

    @GetMapping
    public List<LeaderboardEntryDTO> getLeaderboard() {
        return gameService.getLeaderboard();
    }
}