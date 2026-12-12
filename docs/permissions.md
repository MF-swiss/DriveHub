# Berechtigungskonzept

Die Rollen `DRIVER` und `ADMIN` stehen im signierten JWT. Der Server prüft jede
Berechtigung; das Ausblenden von Admin-Aktionen im Frontend ist nur eine
zusätzliche Bedienhilfe.

| Aktion | Anfrage | Fahrer | Admin | Nicht angemeldet |
|---|---|---:|---:|---:|
| Registrieren / anmelden | `POST /api/auth/register`, `/api/auth/login` | ja | ja | ja |
| Aktive Fahrzeuge ansehen | `GET /api/cars` | ja | ja | nein |
| Gesamten Fahrzeugbestand ansehen | `GET /api/cars/manage` | nein, 403 | ja | nein, 401 |
| Fahrzeug erfassen | `POST /api/cars` | nein, 403 | ja | nein, 401 |
| Fahrzeug bearbeiten | `PUT /api/cars/{id}` | nein, 403 | ja | nein, 401 |
| Fahrzeug deaktivieren | `DELETE /api/cars/{id}` | nein, 403 | ja | nein, 401 |
| Fahrzeug wieder aktivieren | `POST /api/cars/{id}/activate` | nein, 403 | ja | nein, 401 |
| Fahrzeug buchen | `POST /api/bookings` | ja | ja | nein, 401 |
| Eigene Buchungen ansehen | `GET /api/bookings/mine` | ja | ja | nein, 401 |
| Eigene Buchung abschliessen | `POST /api/bookings/{id}/complete` | nur eigene Buchung | nur eigene Buchung | nein, 401 |
| Eigene Fahrten ansehen | `GET /api/trips/mine` | ja | ja | nein, 401 |
| Fahrer-Rangliste ansehen | `GET /api/trips/leaderboard` | ja | ja | nein, 401 |

Bei der Registrierung vergibt der Server stets `DRIVER`; ein vom Client
übermitteltes Rollenfeld wird nicht verwendet. `POST`, `PUT` und `DELETE` für
Fahrzeuge sind zusätzlich serverseitig mit `hasRole('ADMIN')` geschützt.
Die Startinstallation erzeugt einen Admin gemäss `DataSeeder`; weitere
Administratoren benötigen eine bewusste Änderung der Rolle in der Datenbank.
