package ch.m223.quiz;

import ch.m223.quiz.repository.AppUserRepository;
import ch.m223.quiz.repository.PlayerStatsRepository;
import org.junit.jupiter.api.AfterEach;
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
class RegisterConflictTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PlayerStatsRepository playerStatsRepository;

    private final HttpClient client = HttpClient.newHttpClient();
    private final String username = "t" + System.currentTimeMillis();

    @AfterEach
    void deleteTestUser() {
        appUserRepository.findByUsername(username).ifPresent(user -> {
            playerStatsRepository.findByPlayer(user).ifPresent(playerStatsRepository::delete);
            appUserRepository.delete(user);
        });
    }

    @Test
    void registerSameNameAtSameMomentReturns201And409() throws Exception {
        List<Callable<Integer>> twoWindows = List.of(this::register, this::register);

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService threads = Executors.newFixedThreadPool(2)) {
            for (Future<Integer> result : threads.invokeAll(twoWindows)) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
    }

    private int register() throws Exception {
        String body = """
                {"username": "%s", "password": "%s"}
                """.formatted(username, username);
        URI address = URI.create("http://localhost:" + port + "/api/auth/register");
        HttpRequest request = HttpRequest.newBuilder(address)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }
}