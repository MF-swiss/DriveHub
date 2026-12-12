package ch.m223.quiz.repository;

import ch.m223.quiz.model.AppUser;
import ch.m223.quiz.model.PlayerStats;
import org.springframework.data.jpa.repository.JpaRepository;
import ch.m223.quiz.dto.LeaderboardEntryDTO;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface PlayerStatsRepository extends JpaRepository<PlayerStats, Long> {

    Optional<PlayerStats> findByPlayer(AppUser player);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PlayerStats> findForUpdateByPlayer(AppUser player);

    @Query("""
        select new ch.m223.quiz.dto.LeaderboardEntryDTO(
            s.player.username,
            s.bestScore,
            s.gamesPlayed)
        from PlayerStats s
        where s.gamesPlayed > 0
        order by s.bestScore desc, s.player.username
        """)
    List<LeaderboardEntryDTO> findLeaderboard();
}