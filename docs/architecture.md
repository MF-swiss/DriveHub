# Architektur

Wie die Quiz-App gebaut ist und warum so. Stand nach 06B.

## Architekturvarianten

| Variante | Heisst | In der Quiz-App |
|---|---|---|
| Client/Server | Browser und Server arbeiten getrennt zusammen | React-Frontend als Client, Spring Boot als Server |
| Multi-Tier | Anwendung besteht aus mehreren Ebenen | Frontend, Backend und PostgreSQL-Datenbank |
| Schichten | Jede Schicht hat eine klar definierte Aufgabe | Controller → Service → Repository → Datenbank |
| Middleware | Software zwischen Anwendung und Betriebssystem | Spring Boot, Spring Security, Hibernate/JPA |
| Framework und Klassenbibliothek | Framework steuert den Ablauf, Bibliothek wird aufgerufen | Spring Boot ist Framework, Java Collections und JWT-Bibliotheken sind Klassenbibliotheken |
| Monolith | Backend läuft als eine Anwendung | Die gesamte API läuft in einem Spring-Boot-Projekt |
| Getrennte Dienste | Mehrere unabhängig laufende Services | nicht gebaut |

## Warum die Quiz-App so gebaut ist

Die Quiz-App benötigt einen zentralen Server und eine gemeinsame Datenbank, damit mehrere Benutzer gleichzeitig dieselben Fragen, Kategorien, Spiele und Statistiken verwenden können. Ein Monolith vereinfacht die Entwicklung, weil alle Funktionen in einem Projekt laufen und Transaktionen über mehrere Tabellen einfach möglich sind. Die Schichten trennen Zuständigkeiten klar voneinander und erleichtern Wartung und Tests. Bei getrennten Diensten müsste `saveGame` über mehrere Services kommunizieren, zum Beispiel für Spielrunden, Antworten und Statistiken, wodurch Fehlerbehandlung und Transaktionen deutlich komplizierter würden.

## Der Weg einer Anfrage

Jede Anfrage läuft zuerst durch Spring Security. Wird sie unterwegs abgelehnt, geht die Fehlermeldung sofort an den Browser oder Bruno zurück. Nur gültige Anfragen erreichen Controller und Service.

| Rote Antwort | Wann | So siehst du sie in Bruno |
|---|---|---|
| 401 bei 1 | Kein Token vorhanden | `getProfile` ohne Anmeldung |
| 401 oder 403 bei 2 | Ungültiges, abgelaufenes oder manipuliertes Token | JWT mit falscher Signatur |
| 403 bei 3 | Rolle oder Berechtigung fehlt | `getUsers` als PLAYER |
| 400 beim Controller | DTO-Validierung schlägt fehl | `registerInvalid` |
| 400, 403, 404, 409 beim Service | Fachliche Regel verletzt | `saveGameUnknownQuestion`, `deleteGameAsLea`, `deleteGameUnknown`, `updateQuestionWithOldVersion` |