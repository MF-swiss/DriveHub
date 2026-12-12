package ch.m223.drivehub.config;

import ch.m223.drivehub.model.AppUser;
import ch.m223.drivehub.model.Role;
import ch.m223.drivehub.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;


@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedPassword;

    public DataSeeder(AppUserRepository appUserRepository,
                    PasswordEncoder passwordEncoder,
                    @Value("${drivehub.seed.password}") String seedPassword) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedPassword = seedPassword;
    }
    @Override
    public void run(String... args) {
        appUserRepository.migratePlayersToDrivers();
        if (appUserRepository.count() == 0) {
            appUserRepository.saveAll(List.of(
                    new AppUser("admin", passwordEncoder.encode(seedPassword), Role.ADMIN),
                    new AppUser("driver1", passwordEncoder.encode(seedPassword), Role.DRIVER),
                    new AppUser("driver2", passwordEncoder.encode(seedPassword), Role.DRIVER)
            ));
        }
    }
}
