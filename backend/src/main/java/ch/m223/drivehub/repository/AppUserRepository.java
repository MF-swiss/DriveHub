package ch.m223.drivehub.repository;

import ch.m223.drivehub.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    boolean existsByUsername(String username);

    Optional<AppUser> findByUsername(String username);

    @Modifying
    @Transactional
    @Query("update AppUser u set u.role = ch.m223.drivehub.model.Role.DRIVER where u.role = ch.m223.drivehub.model.Role.PLAYER")
    int migratePlayersToDrivers();
}
