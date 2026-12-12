package ch.m223.quiz.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "game_answers")
public class GameAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private GameSession game;

    @ManyToOne
    private Question question;

    private String chosen;

    private boolean correct;

    public GameAnswer() {
    }

    public GameAnswer(GameSession game, Question question, String chosen, boolean correct) {
        this.game = game;
        this.question = question;
        this.chosen = chosen;
        this.correct = correct;
    }
}
