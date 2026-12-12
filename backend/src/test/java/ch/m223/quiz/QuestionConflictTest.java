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