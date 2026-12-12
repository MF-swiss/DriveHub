package ch.m223.quiz.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Table(name = "game_sessions")
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AppUser player;

    private Instant playedAt;

    private int score;

    private int total;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL)
    private List<GameAnswer> answers = new ArrayList<>();

    public GameSession() {
    }

    public GameSession(AppUser player, Instant playedAt) {
        this.player = player;
        this.playedAt = playedAt;
    }

    public Long getId() {
        return id;
    }

    public AppUser getPlayer() {
        return player;
    }


    public Instant getPlayedAt() {
        return playedAt;
    }

    public int getScore() {
        return score;
    }

    public int getTotal() {
        return total;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
