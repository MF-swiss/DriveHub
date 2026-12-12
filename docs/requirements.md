# Anforderungen an DriveHub

DriveHub verwaltet den gemeinsamen Fahrzeugbestand und dokumentiert Buchungen
sowie abgeschlossene Fahrten. Die Anwendung besteht aus einem React-Frontend,
einem Spring-Boot-Backend und einer PostgreSQL-Datenbank.

## Rollen und Funktionen

| Funktion | Fahrer | Admin |
|---|---:|---:|
| Aktive Fahrzeuge und Kilometerstände ansehen | ja | ja |
| Fahrzeug buchen und eigene Buchungen ansehen | ja | ja |
| Eigene Fahrt abschliessen und Fahrthistorie ansehen | ja | ja |
| Fahrer-Rangliste ansehen | ja | ja |
| Fahrzeuge erfassen und bearbeiten | nein | ja |
| Fahrzeuge deaktivieren | nein | ja |
| Inaktive Fahrzeuge ansehen | nein | ja |

Die Registrierung erstellt immer einen Fahrer. Die Rolle kann nicht über
Anfrageparameter oder den Registrierungs-Body gewählt werden.

## Fachregeln

- Eine Buchung enthält ein Fahrzeug sowie einen Start- und Endzeitpunkt.
- Das Enddatum muss nach dem Start liegen; eine Buchung darf nicht mit einem
  bereits vergangenen Start beginnen.
- Zwei Buchungen desselben Fahrzeugs dürfen sich zeitlich nicht überschneiden.
- Nur der Fahrer der Buchung darf sie abschliessen.
- Zum Abschluss werden Start- und Endkilometerstand geprüft. Der Startstand muss
  dem aktuellen Fahrzeugstand entsprechen; der Endstand darf nicht kleiner sein.
- Ein Abschluss speichert den Fahrteintrag, aktualisiert den Fahrzeugstand und
  markiert die Buchung als abgeschlossen – gemeinsam in einer Transaktion.
- Fahrzeuge mit Historie werden nicht physisch gelöscht, sondern deaktiviert.
- Die Rangliste sortiert Fahrer nach insgesamt gefahrenen Kilometern.

## Gleichzeitige Änderungen

Fahrzeuge besitzen eine Versionsnummer (`@Version`). Ein Admin-Formular sendet
die gelesene Version beim Speichern mit. Wird der Datensatz zwischenzeitlich
geändert, antwortet der Server mit HTTP 409; die spätere Änderung überschreibt
die frühere nicht stillschweigend. Buchung und Fahrtabschluss sperren das
betroffene Fahrzeug während der Verfügbarkeits- beziehungsweise
Kilometerstandsprüfung.
