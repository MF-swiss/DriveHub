package ch.m223.quiz.exception;

public class QuestionNotFoundException extends RuntimeException {

    public QuestionNotFoundException(Long id) {
        super("Frage " + id + " gibt es nicht.");
    }
}
