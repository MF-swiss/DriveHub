package ch.m223.drivehub.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ch.m223.drivehub.dto.DriverRankingDTO;
import ch.m223.drivehub.model.CarBooking;
import jakarta.persistence.LockModeType;

public interface CarBookingRepository extends JpaRepository<CarBooking, Long> {

    @Query("""
            select case when count(b) > 0 then true else false end
            from CarBooking b
            where b.car.id = :carId and b.tripRecord is null
                and (b.cancelled is null or b.cancelled = false)
                and b.scheduledStart < :end and b.scheduledEnd > :start
            """)
    boolean existsOverlappingBooking(
            @Param("carId") Long carId,
            @Param("end") LocalDateTime end,
            @Param("start") LocalDateTime start);

    @Query("select b from CarBooking b order by b.scheduledStart desc")
    List<CarBooking> findAllForAdmin();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from CarBooking b where b.id = :id")
    Optional<CarBooking> findForUpdateById(@Param("id") Long id);

    List<CarBooking> findByDriverUsernameOrderByScheduledStartDesc(String username);

    @Query("""
            select b from CarBooking b
            where b.driver.username = :username and b.tripRecord is not null
            order by b.tripRecord.recordedAt desc
            """)
    List<CarBooking> findCompletedTripsByDriverUsername(@Param("username") String username);

    @Query("""
            select new ch.m223.drivehub.dto.DriverRankingDTO(
                b.driver.username, count(b),
                sum(b.tripRecord.endMileage - b.tripRecord.startMileage))
            from CarBooking b
            where b.tripRecord is not null
            group by b.driver.username
            order by sum(b.tripRecord.endMileage - b.tripRecord.startMileage) desc,
                count(b) desc, b.driver.username asc
            """)
    List<DriverRankingDTO> findDriverRanking();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from CarBooking b where b.id = :id and b.driver.username = :username")
    Optional<CarBooking> findForUpdateByIdAndDriverUsername(
            @Param("id") Long id, @Param("username") String username);
}
