package ch.m223.quiz.config;

import ch.m223.quiz.model.Category;
import ch.m223.quiz.model.Question;
import ch.m223.quiz.model.AppUser;
import ch.m223.quiz.model.Role;
import ch.m223.quiz.repository.AppUserRepository;
import ch.m223.quiz.repository.CategoryRepository;
import ch.m223.quiz.repository.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ch.m223.quiz.repository.PlayerStatsRepository;
import ch.m223.quiz.model.PlayerStats;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final PlayerStatsRepository playerStatsRepository;
    private final String seedPassword;

    public DataSeeder(CategoryRepository categoryRepository,
                    QuestionRepository questionRepository,
                    AppUserRepository appUserRepository,
                    PasswordEncoder passwordEncoder,
                    PlayerStatsRepository playerStatsRepository,
                    @Value("${quiz.seed.password}") String seedPassword) {

        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.playerStatsRepository = playerStatsRepository;
        this.seedPassword = seedPassword;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            Category technik = categoryRepository.save(new Category("Technik"));
            Category sport = categoryRepository.save(new Category("Sport"));
            Category geografie = categoryRepository.save(new Category("Geografie"));
            questionRepository.saveAll(List.of(
                    new Question(technik, "Welche Sprache versteht jeder Browser?",
                            List.of("Java", "JavaScript", "Python", "C#"), "JavaScript"),
                    new Question(sport, "Wie viele Spieler stehen bei einem Eishockeyteam auf dem Eis?",
                            List.of("5", "6", "7", "11"), "6"),
                    new Question(geografie, "Welcher Kanton ist der grösste der Schweiz?",
                            List.of("Bern", "Wallis", "Graubünden", "Zürich"), "Graubünden")));
        }
        if (appUserRepository.count() == 0) {
            appUserRepository.saveAll(List.of(
                    new AppUser("admin", passwordEncoder.encode(seedPassword), Role.ADMIN),
                    new AppUser("lea", passwordEncoder.encode(seedPassword), Role.PLAYER),
                    new AppUser("noah", passwordEncoder.encode(seedPassword), Role.PLAYER)
        ));
    }

        for (AppUser user : appUserRepository.findAll()) {

            if (playerStatsRepository.findByPlayer(user).isEmpty()) {

                playerStatsRepository.save(
                        new PlayerStats(user)
                );
            }
        }
    }
}

