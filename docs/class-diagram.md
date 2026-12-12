# Klassendiagramm

Zentrale fachliche Klassen von DriveHub.

```mermaid
classDiagram
class AppUser {
    Long id
    String username
    String passwordHash
    Role role
}

class Role {
    DRIVER
    ADMIN
}

class Car {
    Long id
    String make
    String model
    String licensePlate
    long mileage
    boolean active
    Long version
}

class CarBooking {
    Long id
    LocalDateTime scheduledStart
    LocalDateTime scheduledEnd
    TripRecord tripRecord
}

class TripRecord {
    Instant recordedAt
    long startMileage
    long endMileage
}

AppUser --> Role
AppUser "1" --> "*" CarBooking : books
Car "1" --> "*" CarBooking
CarBooking *-- "0..1" TripRecord : embedded on completion
```

`Car.version` schützt Admin-Änderungen vor dem Überschreiben veralteter Daten.
DriveHub verwendet drei JPA-Entities: `AppUser`, `Car` und `CarBooking`.
`TripRecord` ist ein eingebetteter Wert in einer abgeschlossenen Buchung, keine
zusätzliche Entity. In derselben Datenbanktransaktion wird der neue
Kilometerstand des `Car` gespeichert.
