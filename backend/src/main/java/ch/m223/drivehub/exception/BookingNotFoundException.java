package ch.m223.drivehub.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(Long id) {
        super("Die Buchung mit der Nummer " + id + " wurde nicht gefunden oder gehört nicht zu deinem Konto.");
    }
}
