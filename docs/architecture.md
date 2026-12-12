# Architektur

Wie DriveHub aufgebaut ist.

## Architekturvarianten

| Variante | Heisst | In DriveHub |
|---|---|---|
| Client/Server | Browser und Server arbeiten getrennt zusammen | React-Frontend als Client, Spring Boot als Server |
| Multi-Tier | Anwendung besteht aus mehreren Ebenen | Frontend, Backend und PostgreSQL-Datenbank |
| Schichten | Jede Schicht hat eine klar definierte Aufgabe | Controller → Service → Repository → Datenbank |
| Middleware | Software zwischen Anwendung und Betriebssystem | Spring Boot, Spring Security, Hibernate/JPA |
| Framework und Klassenbibliothek | Framework steuert den Ablauf, Bibliothek wird aufgerufen | Spring Boot ist Framework, Java Collections und JWT-Bibliotheken sind Klassenbibliotheken |
| Monolith | Backend läuft als eine Anwendung | Die gesamte API läuft in einem Spring-Boot-Projekt |
| Getrennte Dienste | Mehrere unabhängig laufende Services | nicht gebaut |

## Warum DriveHub so gebaut ist

DriveHub benötigt einen zentralen Server und eine gemeinsame Datenbank, damit mehrere Fahrer denselben Fahrzeugbestand und eine gemeinsame Fahrtenhistorie verwenden können. Ein Monolith vereinfacht die Entwicklung, weil Buchungen, Fahrten und Kilometerstände innerhalb einer Transaktion aktualisiert werden können. Die Schichten trennen Zuständigkeiten klar voneinander und erleichtern Wartung und Tests.

## Der Weg einer Anfrage

Jede Anfrage läuft zuerst durch Spring Security. Wird sie unterwegs abgelehnt, geht die Fehlermeldung sofort an den Browser oder Bruno zurück. Nur gültige Anfragen erreichen Controller und Service.

| Rote Antwort | Wann | So siehst du sie in Bruno |
|---|---|---|
| 401 bei 1 | Kein Token vorhanden | `GET /api/cars` ohne Anmeldung |
| 401 oder 403 bei 2 | Ungültiges, abgelaufenes oder manipuliertes Token | JWT mit falscher Signatur |
| 403 bei 3 | Rolle oder Berechtigung fehlt | Fahrzeugänderung als DRIVER |
| 400 beim Controller | DTO-Validierung schlägt fehl | ungültige Fahrzeug- oder Buchungsdaten |
| 404 oder 409 beim Service | Fachliche Regel verletzt oder konkurrierende Änderung | Buchungskollision, veraltete Fahrzeugversion oder unpassender Kilometerstand |