05B Auftrag: Multi-User testen
Modul 223 Multi-User-Applikationen, Tag 3 Vormittag. Arbeitszeit 62 Minuten. Version 1 vom 23.10.2026.

62 Minuten

DAS MACHST DU

Teil A zuerst das Soll
11 Minuten
Teil B Rechte und fremde Daten
28 Minuten
Teil C zwei und viele gleichzeitig
23 Minuten
Du schreibst zuerst die Testspezifikation und dann die Tests dazu: für Rollen, fremde Daten, zwei gleichzeitig und viele gleichzeitig, im Backend und im Frontend. Warum das so aufgebaut ist, steht in der Einführung zu 05B. Fertig bist du, wenn .\mvnw test zehn grüne Tests zeigt, npm test fünf, in docs/test-spec.md jedes Soll ein Ist hat und der Commit 05B Multi-User testen auf GitHub liegt.

Teil A, zuerst das Soll 11 Minuten
Was du brauchst
Baustein	Wofür
.\mvnw test	Lässt alle Tests im Backend laufen, im Terminal von IntelliJ
npm test	Lässt alle Tests im Frontend laufen, im Terminal von VS Code
docs/test-spec.md	Die Testspezifikation mit Soll und Ist
Schritt 1Alles läuft 2 Min

Starte Docker Desktop. Im Terminal von VS Code, im Hauptordner C:\M223\m223-quiz, zeigt docker ps den Container m223-postgres mit Up. Fehlt er, docker compose up -d. Meldet docker ps failed to connect to the docker API, läuft Docker Desktop noch nicht.

In IntelliJ ist backend offen, in VS Code der Hauptordner. Backend und Frontend müssen für die Tests nicht laufen, dürfen aber.

Schritt 2Was heute schon getestet wird 3 Min

Öffne in IntelliJ unten das Terminal, es steht im Ordner backend. Auf dem Mac ./mvnw test:

.\mvnw test
Am Schluss stehen Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 und BUILD SUCCESS. Die zwei Tests kommen aus dem Startpunkt: contextLoads startet die ganze App mit der Datenbank, QuestionMapperTest prüft den Mapper.

Im Terminal von VS Code cd frontend und npm test: Tests 2 passed (2), die zwei Tests für validateQuestion. Vier Tests, und keiner fragt, wer etwas tut.

Schritt 3Die Testspezifikation 6 Min

Leg in VS Code im Ordner docs die Datei test-spec.md an, rechte Maustaste auf docs, New File. Kopier dieses Gerüst hinein:

# Testspezifikation

Was die Quiz-App können muss, wenn mehrere Personen sie gleichzeitig benutzen, und wie wir es prüfen. Stand nach 05B.

## Wie wir testen

- Die Tests im Backend laufen mit `.\mvnw test` gegen die Entwicklungsdatenbank in Docker (`m223-postgres`), wie die App selbst. Docker Desktop muss laufen.
- Ein Test legt nur eigene Daten an und löscht sie am Schluss wieder. Er löscht nie Daten, mit denen jemand im Browser spielt.
- Wer bei zwei gleichzeitigen Anfragen zuerst ankommt, ist Zufall. Ein Test für gleichzeitigen Zugriff prüft darum nur, was in jeder Reihenfolge gilt.
- Die Tests im Frontend laufen mit `npm test`, ohne Backend.

## Funktionale Fälle

| Nr | Fall | Wer | Soll | Test | Ist |
|---|---|---|---|---|---|
| F1 | Alle Benutzer sehen | nicht angemeldet | | `AppUserControllerTest` | |
| F2 | Alle Benutzer sehen | `lea`, Rolle `PLAYER` | | `AppUserControllerTest` | |
| F3 | Alle Benutzer sehen | `admin`, Rolle `ADMIN` | | `AppUserControllerTest` | |
| F4 | Eine fremde Spielrunde löschen | `lea`, die Spielrunde gehört `noah` | | `GameServiceTest` | |
| F5 | Die Punkte eines Spiels | `lea` schickt 2 Antworten, 1 richtig | | `GameServiceTest` | |
| F6 | Dieselbe Frage im selben Moment speichern | zwei Fenster `admin`, beide mit Version 0 | | `QuestionConflictTest` | |
| F7 | Mit einer alten Version speichern | Fenster B speichert nach Fenster A, beide hatten Version 0 | | `QuestionConflictTest` | |
| F8 | Das Token geht mit | `lea` ist im Browser angemeldet | | `api.test.js` | |
| F9 | Die Anmeldung ist abgelaufen | der Server antwortet 401 | | `api.test.js` | |
| F10 | Das Recht fehlt | der Server antwortet 403 | | `api.test.js` | |
### Stand nach 06A
| F11 | Zwei Registrierungen mit demselben Namen im selben Moment | zwei Fenster ohne Anmeldung | einmal 201, einmal 409, egal wer zuerst ist | RegisterConflictTest | 201 und 409, grün |

## Nicht-funktionaler Fall

| Nr | Anforderung | Messung | Ziel | Test | Ist |
|---|---|---|---|---|---|
| N1 | Die Fragenliste bleibt schnell, wenn viele gleichzeitig spielen | 20 Personen holen zusammen 200-mal `GET /api/questions` | | `QuestionLoadTest` | |

## Protokoll

| Datum | Stand | Rechner | Ergebnis |
|---|---|---|---|
| | | | |
Füll Soll für F1 bis F10 und Ziel für N1, mit dem Statuscode oder in wenigen Worten. Hilfe geben docs/permissions.md, 05A, 04B, 03A und für N1 die Einführung. Ist und Protokoll bleiben leer bis Schritt 11.

So prüfst du Teil A.

.\mvnw test zeigt Tests run: 2, Failures: 0, npm test 2 passed.
docs/test-spec.md hat zehn funktionale Fälle und einen nicht-funktionalen, jeder mit Soll, das Ist ist noch leer.
Das Ziel von N1 hat eine Zahl.
Teil B, Rechte und fremde Daten 28 Minuten
Was du brauchst
Baustein	Wofür
@Mock, @InjectMocks	Mockito baut Platzhalter für die Repositories und gibt sie dem echten Service
when(...).thenReturn(...)	Sagt einem Mock, was er antwortet
assertThrows, verify(..., never())	Prüft, dass eine Exception fliegt und etwas nie aufgerufen wird
@WebMvcTest, @MockitoBean	Startet nur einen Controller mit Spring Security, der Service ist ein Mock
jwt()	Hängt im Test ein Token an die Anfrage
vi.stubGlobal, vi.fn	Ersetzt im Frontend sessionStorage und fetch durch Platzhalter
Schritt 4Der Starter für Tests mit Security 2 Min

Füg im pom.xml unter spring-boot-starter-webmvc-test diesen Block ein:

pom.xml

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-security-test</artifactId>
			<scope>test</scope>
		</dependency>
Keine <version>, er kommt vom Spring-Team wie Spring Security. Klick auf das Symbol mit dem M, damit Maven spring-security-test lädt. Darin steht jwt().

Schritt 5Eine fremde Spielrunde, mit Mockito 7 Min

Leg unter src/test/java im Paket ch.m223.quiz das Paket service an und darin die Klasse GameServiceTest. Ersetz alles unter der Zeile package durch diesen Code und schliess die Klasse unten mit }:

service
/GameServiceTest.java

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameSessionRepository gameSessionRepository;

    @Mock
    private GameAnswerRepository gameAnswerRepository;

    @Mock
    private PlayerStatsRepository playerStatsRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private GameService gameService;

    @Test
    void deleteGameOfOtherPlayerThrows() {
        AppUser noah = new AppUser("noah", "x", Role.PLAYER);
        AppUser lea = new AppUser("lea", "x", Role.PLAYER);
        when(gameSessionRepository.findById(5L)).thenReturn(Optional.of(new GameSession(noah, Instant.now())));
        when(appUserRepository.findByUsername("lea")).thenReturn(Optional.of(lea));

        assertThrows(AccessDeniedException.class, () -> gameService.deleteGame(5L, "lea"));

        verify(gameSessionRepository, never()).delete(any());
    }
Imports mit Alt+Enter, auf dem Mac Option+Enter. Bei AccessDeniedException nimmst du wie in 05A org.springframework.security.access, bei when, verify, never, any und assertThrows Import static method.

Zeile	Bedeutet
@ExtendWith(MockitoExtension.class)	Mockito baut vor jedem Test die Mocks, Spring startet nicht
fünf @Mock	Der GameService braucht seit 04A fünf Repositories, jedes bekommt einen Platzhalter
@InjectMocks	Der echte GameService, die Mocks kommen in seinen Konstruktor
new AppUser("noah", "x", Role.PLAYER)	Eine Person ohne Datenbank, x steht für den Hash
verify(..., never()).delete(any())	Nach der Exception aus assertThrows: gelöscht wurde nichts
Klick auf das grüne Dreieck neben deleteGameOfOtherPlayerThrows und Run: grün. Ohne Datenbank geht das, weil checkOwner aus 05A die Namen vergleicht. Mockito kommt mit dem Starter für Tests, aber nicht vom Spring-Team. Wer pflegt es? Die Antwort steht in der Lösung.

Schritt 6Die Punkte rechnet der Server 5 Min

Unter den ersten Test:

service
/GameServiceTest.java

    @Test
    void saveGameCountsScoreOnServer() {
        AppUser lea = new AppUser("lea", "x", Role.PLAYER);
        Question browser = new Question(new Category("Technik"), "Welche Sprache versteht jeder Browser?",
                List.of("Java", "JavaScript", "Python", "C#"), "JavaScript");
        Question hockey = new Question(new Category("Sport"),
                "Wie viele Spieler stehen bei einem Eishockeyteam auf dem Eis?", List.of("5", "6", "7", "11"), "6");
        when(appUserRepository.findByUsername("lea")).thenReturn(Optional.of(lea));
        when(gameSessionRepository.save(any(GameSession.class))).thenAnswer(call -> call.getArgument(0));
        when(questionRepository.findById(1L)).thenReturn(Optional.of(browser));
        when(questionRepository.findById(2L)).thenReturn(Optional.of(hockey));
        GameFormDTO form = new GameFormDTO(List.of(
                new AnswerFormDTO(1L, "JavaScript"),
                new AnswerFormDTO(2L, "11")));

        GameDTO game = gameService.saveGame(form, "lea");

        assertEquals(1, game.score());
        assertEquals(2, game.total());
    }
Zeile	Bedeutet
thenAnswer(call -> call.getArgument(0))	save gibt zurück, was es bekommt, wie die Datenbank. Ohne die Zeile gibt der Mock null zurück
findById(1L) und findById(2L)	Zwei verschiedene Fragen aus dem Startpunkt
new AnswerFormDTO(2L, "11")	Die falsche Antwort. Im Formular steht keine Punktzahl, nur die gewählten Antworten
assertEquals(1, game.score())	Der Server hat selbst gezählt: eine von zwei richtig
Mit Erweiterung «Jede Frage nur einmal»: der Test bleibt grün, jede Frage kommt nur einmal vor.

Starte die ganze Klasse mit dem grünen Dreieck neben GameServiceTest: zwei grüne Haken.

Schritt 7Rollen mit jwt(), und eine Falle 9 Min

Leg unter src/test/java das Paket controller an und darin AppUserControllerTest:

controller
/AppUserControllerTest.java

package ch.m223.quiz.controller;

import ch.m223.quiz.config.SecurityConfig;
import ch.m223.quiz.dto.AppUserDTO;
import ch.m223.quiz.service.AppUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(AppUserController.class)
@Import(SecurityConfig.class)
class AppUserControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private AppUserService appUserService;

    @Test
    void getAllUsersWithoutTokenReturns401() {
        assertThat(mvc.get().uri("/api/users"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }
MockMvcTester schickt die Anfrage ohne Server, assertThat(...).hasStatus(...) prüft die Antwort.

Die zwei Tests mit Token schreibst du zuerst so, wie die Rolle im echten Token steht, im Claim role aus 02A. Darunter, mit } für die Klasse:

    @Test
    void getAllUsersAsPlayerReturns403() {
        assertThat(mvc.get().uri("/api/users")
                .with(jwt().jwt(token -> token.claim("role", "PLAYER"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void getAllUsersAsAdminReturns200() {
        when(appUserService.getAllUsers()).thenReturn(List.of(new AppUserDTO(1L, "admin", "ADMIN")));

        assertThat(mvc.get().uri("/api/users")
                .with(jwt().jwt(token -> token.claim("role", "ADMIN"))))
                .hasStatus(HttpStatus.OK)
                .bodyJson().extractingPath("$[0].username").isEqualTo("admin");
    }
}
Starte die Klasse. Zwei Tests sind grün, der mit admin ist rot mit [HTTP status code], expected: 200 und but was: 403.

jwt() geht nicht über deinen JwtAuthenticationConverter aus 02B. Sein eigener Converter liest nur den Claim scope, und den setzt jwt() ohne Angabe auf read. Das Token hat also nur SCOPE_read, egal was in role steht. Ersetz die zwei Tests:

controller
/AppUserControllerTest.java

    @Test
    void getAllUsersAsPlayerReturns403() {
        assertThat(mvc.get().uri("/api/users")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void getAllUsersAsAdminReturns200() {
        when(appUserService.getAllUsers()).thenReturn(List.of(new AppUserDTO(1L, "admin", "ADMIN")));

        assertThat(mvc.get().uri("/api/users")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .hasStatus(HttpStatus.OK)
                .bodyJson().extractingPath("$[0].username").isEqualTo("admin");
    }
.authorities(...) setzt die Authority direkt, wie dein Converter sie aus dem Claim macht. Starte die Klasse: drei grüne Haken. Der Test mit PLAYER war schon vorher grün, obwohl das Token gar keine Rolle hatte. Ein grüner Test beweist nur etwas, wenn er rot werden kann.

Im Terminal von IntelliJ .\mvnw test: Tests run: 7, Failures: 0, Errors: 0, Skipped: 0. Zeilen mit WARNING oder Mockito is currently self-attaching darfst du übergehen.

Schritt 8apiFetch im Frontend 5 Min

In VS Code neben src/api.js die Datei src/api.test.js:

src
/api.test.js

import { afterEach, describe, expect, it, vi } from "vitest";
import { apiFetch, setUnauthorizedHandler } from "./api";

function loginAs(username) {
  vi.stubGlobal("sessionStorage", {
    getItem: () => JSON.stringify({ token: `token-von-${username}`, username }),
  });
}

function serverAnswers(status) {
  const fakeFetch = vi.fn(async () => new Response(null, { status }));
  vi.stubGlobal("fetch", fakeFetch);
  return fakeFetch;
}

describe("apiFetch", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("schickt das Token der angemeldeten Person mit", async () => {
    loginAs("lea");
    const fakeFetch = serverAnswers(200);

    await apiFetch("/games/mine");

    expect(fakeFetch).toHaveBeenCalledWith("http://localhost:8080/api/games/mine", {
      headers: { Authorization: "Bearer token-von-lea" },
    });
  });

  it("meldet bei 401 ab", async () => {
    loginAs("lea");
    serverAnswers(401);
    const logout = vi.fn();
    setUnauthorizedHandler(logout);

    await apiFetch("/users/me");

    expect(logout).toHaveBeenCalledTimes(1);
  });

  it("meldet bei 403 nicht ab", async () => {
    loginAs("lea");
    serverAnswers(403);
    const logout = vi.fn();
    setUnauthorizedHandler(logout);

    const response = await apiFetch("/users");

    expect(response.status).toBe(403);
    expect(logout).not.toHaveBeenCalled();
  });
});
Zeile	Bedeutet
vi.stubGlobal("sessionStorage", ...)	Ersetzt im Test den Speicher des Browsers. loginAs("lea") legt dort eine Anmeldung ab wie in 03A
vi.fn(async () => new Response(null, { status }))	Ein nachgemachtes fetch, das mit dem Status antwortet, den du wählst, ohne Backend
toHaveBeenCalledWith(...)	Prüft Adresse und Kopf Authorization
setUnauthorizedHandler(logout)	Wie der Provider aus 03A, nur mit einer Funktion, die mitzählt
vi.unstubAllGlobals()	Nach jedem Test gelten wieder die echten sessionStorage und fetch
Im Terminal von VS Code, im Ordner frontend, npm test: Tests 5 passed (5). Der dritte Test hält fest, was 03A entschieden hat: lea bekommt 403 und bleibt angemeldet. vi gehört zu Vitest, du brauchst keine neue Bibliothek.

Die Ausgabe von mvnw test mit vier Testklassen und sieben grünen Tests, darunter die Ausgabe von npm test mit fünf grünen Tests
So sieht Teil B aus, wenn er stimmt. Fünf neue Tests im Backend, drei im Frontend, keiner braucht ein laufendes Backend.
So prüfst du Teil B.

GameServiceTest hat zwei grüne Tests und startet ohne Spring.
Du hast den roten Test mit expected: 200 und but was: 403 gesehen, jetzt hat AppUserControllerTest drei grüne.
.\mvnw test endet mit Tests run: 7, Failures: 0, npm test mit 5 passed.
Teil C, zwei und viele gleichzeitig 23 Minuten
Was du brauchst
Baustein	Wofür
@SpringBootTest mit RANDOM_PORT	Startet die ganze App mit der Datenbank auf einem freien Port
@LocalServerPort	Die Nummer dieses Ports
HttpClient	Schickt echte Anfragen, aus Java selbst
@BeforeEach, @AfterEach	Legt vor jedem Test eine Testfrage an und löscht sie danach
ExecutorService, invokeAll	Startet mehrere Aufgaben in eigenen Threads und wartet auf alle
Schritt 9Zwei Fenster im Test 9 Min

Leg im Paket ch.m223.quiz, dort wo QuizBackendApplicationTests liegt, die Klasse QuestionConflictTest an:

QuestionConflictTest.java

package ch.m223.quiz;

import ch.m223.quiz.dto.QuestionDTO;
import ch.m223.quiz.dto.QuestionFormDTO;
import ch.m223.quiz.model.AppUser;
import ch.m223.quiz.model.Role;
import ch.m223.quiz.service.QuestionService;
import ch.m223.quiz.service.TokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.jpa.show-sql=false")
class QuestionConflictTest {

    @LocalServerPort
    private int port;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private TokenService tokenService;

    private final HttpClient client = HttpClient.newHttpClient();
    private QuestionDTO question;
    private String token;

    @BeforeEach
    void createTestQuestion() {
        question = questionService.createQuestion(new QuestionFormDTO("Technik",
                "Testfrage für zwei Fenster", List.of("A", "B", "C", "D"), "A", null));
        token = tokenService.createToken(new AppUser("admin", "x", Role.ADMIN));
    }

    @AfterEach
    void deleteTestQuestion() {
        questionService.deleteQuestion(question.id());
    }

    @Test
    void updateAtSameMomentReturns200And409() throws Exception {
        List<Callable<Integer>> twoWindows = List.of(
                () -> update("Fenster A"),
                () -> update("Fenster B"));

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService threads = Executors.newFixedThreadPool(2)) {
            for (Future<Integer> result : threads.invokeAll(twoWindows)) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
    }

    @Test
    void updateWithOldVersionReturns409() throws Exception {
        assertThat(update("Fenster A")).isEqualTo(200);
        assertThat(update("Fenster B")).isEqualTo(409);
    }

    private int update(String text) throws Exception {
        String body = """
                {"category": "Technik", "text": "%s", "answers": ["A", "B", "C", "D"],
                 "correct": "A", "version": %d}
                """.formatted(text, question.version());
        URI address = URI.create("http://localhost:" + port + "/api/questions/" + question.id());
        HttpRequest request = HttpRequest.newBuilder(address)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }
}
Zeile	Bedeutet
RANDOM_PORT	Die App startet für den Test ein zweites Mal, auf einem freien Port
spring.jpa.show-sql=false	Ohne die Zeilen Hibernate: ..., sonst gehen die Resultate im Log unter
createTestQuestion	Eine eigene Frage für den Test, mit Version 0
createToken(...)	Ein echtes Token wie nach dem Login. Ein Passwort steht nirgends im Test
deleteTestQuestion	Läuft nach jedem Test, auch nach einem roten
twoWindows	Zwei Aufgaben, jede schickt PUT mit Version 0
Der zweite Test speichert nacheinander, wie die zwei Fenster in 04B. Klick auf das grüne Dreieck neben der Klasse: zwei grüne Haken. Im Log steht Tomcat started on port mit einer Nummer, die bei jedem Lauf anders ist. In DBeaver zeigt SELECT id, text FROM questions; keine Testfrage, sie ist wieder weg.

Schritt 10Viele gleichzeitig 5 Min

Daneben die Klasse QuestionLoadTest:

QuestionLoadTest.java

package ch.m223.quiz;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.jpa.show-sql=false")
class QuestionLoadTest {

    private static final int PLAYERS = 20;
    private static final int REQUESTS = 200;
    private static final Duration GOAL = Duration.ofSeconds(10);

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void getQuestionsUnderLoadStaysWithinGoal() throws Exception {
        Callable<Integer> onePlayer = this::getQuestions;

        List<Integer> statuses = new ArrayList<>();
        long start = System.nanoTime();
        try (ExecutorService threads = Executors.newFixedThreadPool(PLAYERS)) {
            for (Future<Integer> result : threads.invokeAll(Collections.nCopies(REQUESTS, onePlayer))) {
                statuses.add(result.get());
            }
        }
        Duration measured = Duration.ofNanos(System.nanoTime() - start);

        System.out.println("Lasttest: " + REQUESTS + " Anfragen von " + PLAYERS + " Personen in "
                + measured.toMillis() + " ms, Ziel höchstens " + GOAL.toMillis() + " ms");
        assertThat(statuses).containsOnly(200);
        assertThat(measured).isLessThan(GOAL);
    }

    private int getQuestions() throws Exception {
        URI address = URI.create("http://localhost:" + port + "/api/questions");
        HttpRequest request = HttpRequest.newBuilder(address).build();
        return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }
}
Zeile	Bedeutet
PLAYERS, REQUESTS, GOAL	Die Bedingungen und das Ziel aus N1, oben als Konstanten, damit man sie findet
Collections.nCopies(REQUESTS, onePlayer)	200-mal dieselbe Aufgabe, 20 Threads arbeiten sie ab
System.nanoTime()	Die Zeit vor und nach allen Anfragen
containsOnly(200)	Jede einzelne Antwort ist 200
isLessThan(GOAL)	Unter 10 Sekunden, sonst wird der Test rot
Starte die Klasse. Zwischen den Zeilen von Spring steht Lasttest: 200 Anfragen von 20 Personen in ... ms, Ziel höchstens 10000 ms. Starte sie noch einmal: die Zahl schwankt, das Ziel liegt weit darüber.

Schritt 11Das Ist 7 Min

Im Terminal von IntelliJ .\mvnw test: Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, wie im Bild der Einführung. In VS Code npm test: 5 passed.

Trag in docs/test-spec.md in jede Zeile das Ist ein, zum Beispiel "403, grün". Für N1 schreibst du die gemessene Zeit aus der Zeile Lasttest hinein. Ins Protokoll kommt eine Zeile mit dem heutigen Datum, dem Stand "Commit 05B Multi-User testen", deinem Rechner und den zwei Zeilen Tests run: 10, Failures: 0 und 5 passed.

Schritt 12Commit und Push 2 Min

In Source Control stehen backend/pom.xml, vier neue Testklassen unter backend/src/test, frontend/src/api.test.js und docs/test-spec.md. Tipp 05B Multi-User testen ins Feld, drück Commit, bestätige mit Yes und drück Sync Changes.

Lieber im Terminal? Im Hauptordner, nicht in frontend:

git add .
git commit -m "05B Multi-User testen"
git push
Mehr dazu auf Git im Team.

So prüfst du Teil C.

QuestionConflictTest hat zwei grüne Tests, danach steht keine Testfrage in questions.
Die Zeile Lasttest zeigt eine Zeit unter 10000 ms.
.\mvnw test endet mit Tests run: 10, Failures: 0, und jede Zeile in docs/test-spec.md hat ein Ist.
Auf github.com liegt in m223-quiz die Datei docs/test-spec.md, und der letzte Commit heisst 05B Multi-User testen.
Optionale weitere Übungen
Für den nächsten Block brauchst du keine davon. Ausprobieren machst du am Schluss rückgängig, Erweitern bleibt in deiner App und läuft in allen folgenden Blöcken weiter.

Erweitern
Übung 1, Löschen im Controller-Test 8 Min
GameServiceTest prüft die fremde Spielrunde im Service. Ob daraus über HTTP wirklich 403 wird und ob der Controller den Namen aus dem Token nimmt, prüft ein Test für den GameController. Im Paket controller:

controller
/GameControllerTest.java

package ch.m223.quiz.controller;

import ch.m223.quiz.config.SecurityConfig;
import ch.m223.quiz.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(GameController.class)
@Import(SecurityConfig.class)
class GameControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void deleteGameOfOtherPlayerReturns403() {
        doThrow(new AccessDeniedException("Diese Spielrunde gehört dir nicht."))
                .when(gameService).deleteGame(5L, "lea");

        assertThat(mvc.delete().uri("/api/games/5")
                .with(jwt().jwt(token -> token.subject("lea"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void deleteOwnGameUsesNameFromToken() {
        assertThat(mvc.delete().uri("/api/games/7")
                .with(jwt().jwt(token -> token.subject("lea"))))
                .hasStatus(HttpStatus.NO_CONTENT);

        verify(gameService).deleteGame(7L, "lea");
    }
}
token.subject("lea") setzt den Namen im Token. Starte die Klasse. Lösch dann im zweiten Test .jwt(token -> token.subject("lea")), so dass nur jwt() bleibt, und starte nochmals: welchen Namen bekommt der Service? Hol die Zeile mit Ctrl+Z zurück, auf dem Mac Cmd+Z.

Trag in docs/test-spec.md zwei Fälle F11 und F12 mit Soll und Ist ein. Sichere die Erweiterung mit einem eigenen Commit 05B Erweiterung Löschen im Controller-Test.

Ausprobieren
Übung 2, welcher Test merkt es? 6 Min
Zwei Fehler aus 04B, je einer pro Runde. Nimm im GlobalExceptionHandler beim Handler für 409 ObjectOptimisticLockingFailureException.class aus der Liste, so dass @ExceptionHandler(QuestionChangedException.class) bleibt. Starte QuestionConflictTest. Welcher Test wird rot, und was steht unter Expecting actual? Dann git restore . im Hauptordner.

Setz jetzt in QuestionService.updateQuestion zwei Schrägstriche // vor checkVersion(question, form.version()); und starte die Klasse nochmals. Welcher Test wird jetzt rot? Warum merkt der Test mit zwei Threads diesen Fehler nicht? Zum Schluss wieder git restore ., dann ist git status leer.

Wenn etwas nicht funktioniert
Wie du Meldungen liest: Fehler finden.

Symptom	Wahrscheinliche Ursache	Was du machst
Tests run: 10, Failures: 0, Errors: 4, weiter oben Connection to localhost:5432 refused	Docker oder m223-postgres läuft nicht. Die sechs Tests ohne Datenbank sind trotzdem grün	Docker Desktop starten, docker compose up -d, nochmals
The term 'mvnw' is not recognized	PowerShell startet nichts aus dem aktuellen Ordner ohne .\	.\mvnw test schreiben
NullPointerException mit because "this.gameSessionRepository" is null	Über GameServiceTest fehlt @ExtendWith(MockitoExtension.class)	Zeile ergänzen
Cannot invoke "ch.m223.quiz.model.GameSession.setScore(int)" because "game" is null	Die Zeile mit thenAnswer fehlt, save gibt null zurück	Zeile aus Schritt 6
Unexpected exception type thrown, expected: <java.nio.file.AccessDeniedException>	Falscher Import	org.springframework.security.access.AccessDeniedException
package org.springframework.security.test.web.servlet.request does not exist	Der Starter aus Schritt 4 fehlt, oder Maven hat nicht neu geladen	Schritt 4 prüfen, Symbol mit dem M
No qualifying bean of type 'ch.m223.quiz.service.AppUserService'	Im Controller-Test steht @Mock statt @MockitoBean	@MockitoBean aus org.springframework.test.context.bean.override.mockito
Der Test mit PLAYER meldet expected: 403 und but was: 200	@Import(SecurityConfig.class) fehlt, es gelten die Regeln von Spring ohne @PreAuthorize	Zeile über der Klasse ergänzen
Der Test mit admin meldet expected: 200 und but was: 403	Die Rolle steht im Claim role statt in .authorities(...)	Schritt 7, die zweite Fassung
Could not resolve placeholder 'local.server.port'	Bei @SpringBootTest fehlt webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT	Kopf der Klasse aus Schritt 9
ReferenceError: sessionStorage is not defined	Der Test ruft apiFetch ohne loginAs(...)	loginAs("lea") als erste Zeile des Tests