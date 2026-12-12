package ch.m223.drivehub.service;

import ch.m223.drivehub.dto.TripCompletionDTO;
import ch.m223.drivehub.model.AppUser;
import ch.m223.drivehub.model.BookingStatus;
import ch.m223.drivehub.model.Car;
import ch.m223.drivehub.model.CarBooking;
import ch.m223.drivehub.model.Role;
import ch.m223.drivehub.repository.AppUserRepository;
import ch.m223.drivehub.repository.CarBookingRepository;
import ch.m223.drivehub.repository.CarRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
class BookingTransactionTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private AppUserRepository appUserRepository;
    @Autowired
    private CarRepository carRepository;
    @Autowired
    private CarBookingRepository bookingRepository;
    @MockitoSpyBean
    private CarBookingRepository bookingRepositorySpy;

    private String username;
    private Long carId;
    private Long bookingId;
    private Long cancellableBookingId;

    @BeforeEach
    void createBooking() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        username = "rollback" + suffix;
        AppUser driver = appUserRepository.save(new AppUser(username, "not-a-login-hash", Role.DRIVER));
        Car car = carRepository.save(new Car("Volvo", "V60", "RB" + suffix, 42000));
        CarBooking booking = bookingRepository.save(new CarBooking(car, driver,
                LocalDateTime.now().minusMinutes(1), LocalDateTime.now().plusHours(1)));
        carId = car.getId();
        bookingId = booking.getId();
    }

    @AfterEach
    void deleteBooking() {
        if (bookingId != null) {
            bookingRepository.deleteById(bookingId);
        }
        if (cancellableBookingId != null) {
            bookingRepository.deleteById(cancellableBookingId);
        }
        if (carId != null) {
            carRepository.deleteById(carId);
        }
        if (username != null) {
            appUserRepository.findByUsername(username).ifPresent(appUserRepository::delete);
        }
    }

    @Test
    void bookingPersistenceFailureRollsBackMileageAndTripRecord() {
        doThrow(new DataIntegrityViolationException("simulated booking persistence failure"))
                .when(bookingRepositorySpy).save(any(CarBooking.class));

        assertThrows(DataIntegrityViolationException.class, () -> bookingService.complete(
                bookingId, new TripCompletionDTO(42000L, 42125L), username));

        assertEquals(42000L, carRepository.findById(carId).orElseThrow().getMileage());
        assertEquals(BookingStatus.BOOKED,
                bookingRepository.findById(bookingId).orElseThrow().getStatus());
    }

    @Test
    void successfulCompletionPersistsMileageHistoryAndRanking() {
        var completed = bookingService.complete(
                bookingId, new TripCompletionDTO(42000L, 42125L), username);

        assertEquals(42125L, carRepository.findById(carId).orElseThrow().getMileage());
        assertEquals(BookingStatus.COMPLETED,
                bookingRepository.findById(bookingId).orElseThrow().getStatus());
        assertEquals(1, bookingService.getMyTrips(username).size());
        assertEquals(125L, completed.distanceKm());
        var rankingEntry = bookingService.getRanking().stream()
                .filter(entry -> entry.username().equals(username))
                .findFirst().orElseThrow();
        assertEquals(1L, rankingEntry.completedTrips());
        assertEquals(125L, rankingEntry.totalKilometers());
    }

    @Test
    void cancellingFutureBookingReleasesItsTimeSlot() {
        LocalDateTime start = LocalDateTime.now().plusHours(2);
        LocalDateTime end = start.plusHours(1);
        AppUser driver = appUserRepository.findByUsername(username).orElseThrow();
        Car car = carRepository.findById(carId).orElseThrow();
        CarBooking futureBooking = bookingRepository.save(new CarBooking(car, driver, start, end));
        cancellableBookingId = futureBooking.getId();

        assertEquals("CANCELLED", bookingService.cancel(cancellableBookingId).status());
        assertFalse(bookingRepository.existsOverlappingBooking(carId, end, start));
    }
}
