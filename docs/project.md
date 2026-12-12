# DriveHub – Projekt und User Stories

## Thema

DriveHub verwaltet Fahrzeuge, Buchungen und abgeschlossene Fahrten für mehrere
Benutzer. Fahrer teilen sich denselben Fahrzeugbestand; jede Person sieht nur
ihre eigenen Buchungen und Fahrten. Admins verwalten die Flotte.

## Rollen

- **DRIVER:** aktive Fahrzeuge ansehen, buchen, eigene Fahrten abschliessen,
  eigene Historie und Rangliste ansehen.
- **ADMIN:** alle Fahrerfunktionen sowie Fahrzeuge erfassen, ändern,
  deaktivieren und wieder aktivieren.

Die Registrierung weist serverseitig immer `DRIVER` zu. Ein Request kann sich
keine Admin-Rolle geben.

## User Stories

1. Als Fahrer möchte ich mich registrieren und anmelden, damit meine Buchungen
   und Fahrten meiner Identität zugeordnet sind.
2. Als Fahrer möchte ich aktive Fahrzeuge samt Kilometerstand ansehen und für
   einen freien zukünftigen Zeitraum buchen, damit ich ein Fahrzeug reservieren
   kann.
3. Als Fahrer möchte ich meine eigene Buchung abschliessen und Start- sowie
   Endkilometer erfassen, damit der Fahrzeugstand und meine Fahrthistorie
   zuverlässig aktualisiert werden.
4. Als Fahrer möchte ich nur meine eigenen Buchungen und Fahrten sehen, damit
   andere Benutzer meine Daten nicht einsehen oder verändern können.
5. Als Fahrer möchte ich die Fahrer-Rangliste nach gefahrenen Kilometern sehen.
6. Als Admin möchte ich Fahrzeuge erfassen, bearbeiten, deaktivieren und
   reaktivieren, damit der Fahrzeugbestand aktuell bleibt.
7. Als Admin möchte ich bei einer gleichzeitigen Änderung einen Konflikt sehen,
   statt unbemerkt eine Änderung einer anderen Person zu überschreiben.

## Fachliche Regeln

- Eine Buchung ist einem Fahrer und einem Fahrzeug zugeordnet.
- Buchungszeiträume desselben Fahrzeugs dürfen sich nicht überschneiden.
- Nur der Besitzer kann eine Buchung abschliessen; fremde IDs antworten mit
  404, ohne Daten offenzulegen.
- Der Startkilometerstand muss dem aktuellen Fahrzeugstand entsprechen; der
  Endstand darf nicht darunter liegen.
- Fahrt, Buchungsstatus und neuer Fahrzeugstand werden in einer Transaktion
  gespeichert oder gemeinsam zurückgerollt.
- `@Version` schützt Fahrzeuge vor konkurrierenden Admin-Änderungen; ein
  veralteter Schreibversuch antwortet mit 409.

## Entities

`AppUser` und die zwei fachlichen Entities `Car` und `CarBooking` bilden den
Kern. Eine abgeschlossene `CarBooking` enthält den eingebetteten Wert
`TripRecord` mit Zeit und Kilometerständen. Die Beziehungen sind im
[Klassendiagramm](class-diagram.md) dargestellt.
