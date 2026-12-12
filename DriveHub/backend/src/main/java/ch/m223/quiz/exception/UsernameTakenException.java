package ch.m223.quiz.exception;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String username) {
        super("Der Benutzername " + username + " ist bereits vergeben.");
    }
}
