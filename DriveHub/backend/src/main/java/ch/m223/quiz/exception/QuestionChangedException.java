package ch.m223.quiz.exception;

public class QuestionChangedException extends RuntimeException {

    public QuestionChangedException() {
        super("Die Frage wurde inzwischen von jemand anderem geändert. Lade sie neu und versuche es nochmals.");
    }
}