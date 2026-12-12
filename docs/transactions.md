# Transaktionen

Welche Methoden der Quiz-App mehrere Schritte zusammenfassen, was bei einem Fehler passiert und wie sie sich gegen gleichzeitige Anfragen schützen. Stand nach 06A.

## So arbeitet die Datenbank

- Isolationsstufe:
- Methoden eines Repository:
- Rollback:
- Connection Pool:
- Im Log sichtbar mit:

## Methoden mit @Transactional

| Methode | Was zusammengehört | Bei einem Fehler | Sperre |
|---|---|---|---|
| `AppUserService.register` | | | |
| `GameService.saveGame` | | | |
| `GameService.deleteGame` | | | |

## Ohne @Transactional

| Methode | Warum keine | Bei einem Fehler | Schutz |
|---|---|---|---|
| `QuestionService.updateQuestion` | | | |
| `QuestionService.deleteQuestion` | | | |