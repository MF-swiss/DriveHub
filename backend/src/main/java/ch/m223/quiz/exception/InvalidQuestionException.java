package ch.m223.quiz.exception;

public class InvalidQuestionException extends RuntimeException {

    private final String field;

    public InvalidQuestionException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
