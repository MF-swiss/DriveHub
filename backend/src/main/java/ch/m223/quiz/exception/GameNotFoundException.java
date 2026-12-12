package ch.m223.quiz.exception;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(Long id) {
        super("Spielrunde " + id + " gibt es nicht.");
    }
}