# Klassendiagramm

Stand nach 06B.

```mermaid
classDiagram

class AppUser {
    Long id
    String username
    String passwordHash
    Role role
}

class Role {
    PLAYER
    ADMIN
}

class PlayerStats {
    Long id
    int gamesPlayed
    int bestScore
    int totalScore
    addGame(score)
    recalculate(games)
}

class Category {
    Long id
    String name
}

class Question {
    Long id
    String text
    List<String> answers
    String correct
    Long version
}

class GameSession {
    Long id
    Instant playedAt
    int score
    int total
}

class GameAnswer {
    Long id
    String chosen
    boolean correct
}

AppUser --> Role
AppUser "1" --> "1" PlayerStats

Category "1" --> "*" Question

AppUser "1" --> "*" GameSession

GameSession "1" --> "*" GameAnswer
Question "1" --> "*" GameAnswer
```

## Änderungen seit 04A

### AppUser

Neu hinzugekommen:

- passwordHash
- role

### Role

Neue Enumeration:

- PLAYER
- ADMIN

### Category

Neue Entität:

- id
- name

Eine Kategorie besitzt mehrere Fragen.

### Question

Neu hinzugekommen:

- answers
- version

Die Version wird für Optimistic Locking verwendet.

### PlayerStats

Neu:

- recalculate(games)

Seit 06A besitzt jede registrierte Person automatisch genau eine Statistik.

### GameSession und GameAnswer

Eine Spielrunde besitzt mehrere Antworten. Jede Antwort gehört zu genau einer Frage und genau einer Spielrunde.