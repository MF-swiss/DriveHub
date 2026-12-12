package ch.m223.quiz.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "player_stats")
public class PlayerStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private AppUser player;

    private int gamesPlayed;

    private int bestScore;

    private int totalScore;

    public PlayerStats() {
    }

    public PlayerStats(AppUser player) {
        this.player = player;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getBestScore() {
        return bestScore;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public AppUser getPlayer() {
        return player;
    }

    public void addGame(int score) {
        gamesPlayed = gamesPlayed + 1;
        totalScore = totalScore + score;
        bestScore = Math.max(bestScore, score);
    }

    public void recalculate(List<GameSession> games) {
        gamesPlayed = 0;
        totalScore = 0;
        bestScore = 0;

        for (GameSession game : games) {
            addGame(game.getScore());
        }
    }
}