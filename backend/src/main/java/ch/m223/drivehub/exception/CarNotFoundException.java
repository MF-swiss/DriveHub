package ch.m223.drivehub.exception;

public class CarNotFoundException extends RuntimeException {
    public CarNotFoundException(Long id) {
        super("Das Fahrzeug mit der Nummer " + id + " wurde nicht gefunden.");
    }
}
