package ch.m223.drivehub.exception;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String username) {
        super("Der Benutzername " + username + " ist bereits vergeben.");
    }
}
