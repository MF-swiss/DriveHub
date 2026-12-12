# Berechtigungskonzept

Wer darf was in der Quiz-App, Stand nach 02B. Geprüft mit Bruno als `admin`, als `lea` und ohne Token.

| Aktion | Anfrage | ADMIN | PLAYER | nicht angemeldet |
|---|---|---|---|---|
| Fragen und Kategorien lesen, Quiz spielen | `GET /api/questions`, `GET /api/categories` | ja | ja | ja |
| Sich registrieren | `POST /api/auth/register` | ja | ja | ja |
| Sich anmelden | `POST /api/auth/login` | ja | ja | ja |
| Eine Frage erfassen | `POST /api/questions` | ja | nein, 403 | nein, 401 |
| Eine Frage ändern | `PUT /api/questions/{id}` | ja | nein, 403 | nein, 401 |
| Eine Frage löschen | `DELETE /api/questions/{id}` | ja | nein, 403 | nein, 401 |
| Alle Benutzer sehen | `GET /api/users` | ja | nein, 403 | nein, 401 |

Wo der Server prüft: die Regeln für `/api/questions` stehen in der `SecurityConfig`, `GET /api/users` schützt `@PreAuthorize` im `AppUserController`. Die Rolle steht im Token, vergeben hat sie der Server, nie der Body einer Anfrage.

Wer `ADMIN` wird, entscheidet nicht die App: den ersten legt der `DataSeeder` an, weitere setzt jemand mit Zugriff auf die Datenbank von Hand, mit `UPDATE app_users SET role = 'ADMIN' WHERE username = '...';` in DBeaver.