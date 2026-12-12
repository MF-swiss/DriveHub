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