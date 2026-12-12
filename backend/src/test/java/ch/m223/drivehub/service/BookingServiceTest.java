package ch.m223.drivehub.service;

import ch.m223.drivehub.dto.TripCompletionDTO;
import ch.m223.drivehub.dto.BookingFormDTO;
import ch.m223.drivehub.exception.BookingConflictException;
import ch.m223.drivehub.exception.BookingNotFoundException;
import ch.m223.drivehub.model.AppUser;
import ch.m223.drivehub.model.Car;
import ch.m223.drivehub.model.CarBooking;
import ch.m223.drivehub.model.Role;
import ch.m223.drivehub.repository.AppUserRepository;
import ch.m223.drivehub.repository.CarBookingRepository;
import ch.m223.drivehub.repository.CarRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private CarRepository carRepository;
    @Mock
    private CarBookingRepository bookingRepository;
    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void completingTripUpdatesMileageAndStoresHistoryEntry() {
        Car car = new Car("Volvo", "V60", "ZH 123456", 42000);
        AppUser driver = new AppUser("driver1", "hash", Role.DRIVER);
        CarBooking booking = new CarBooking(car, driver, LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusHours(1));
        when(bookingRepository.findForUpdateByIdAndDriverUsername(7L, "driver1"))
                .thenReturn(Optional.of(booking));
        when(carRepository.findForUpdateById(null)).thenReturn(Optional.of(car));
        when(bookingRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var savedTrip = bookingService.complete(7L, new TripCompletionDTO(42000L, 42125L), "driver1");

        assertEquals(42125, car.getMileage());
        assertEquals("COMPLETED", booking.getStatus().name());
        assertEquals(125, savedTrip.distanceKm());
        verify(bookingRepository).save(booking);
    }

    @Test
    void staleStartingMileageDoesNotWriteTripOrChangeVehicle() {
        Car car = new Car("Volvo", "V60", "ZH 123456", 42000);
        AppUser driver = new AppUser("driver1", "hash", Role.DRIVER);
        CarBooking booking = new CarBooking(car, driver, LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusHours(1));
        when(bookingRepository.findForUpdateByIdAndDriverUsername(7L, "driver1"))
                .thenReturn(Optional.of(booking));
        when(carRepository.findForUpdateById(null)).thenReturn(Optional.of(car));

        assertThrows(BookingConflictException.class,
                () -> bookingService.complete(7L, new TripCompletionDTO(41900L, 42125L), "driver1"));

        assertEquals(42000, car.getMileage());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void anotherDriversBookingIsNotFoundAndNoOtherDataIsTouched() {
        when(bookingRepository.findForUpdateByIdAndDriverUsername(7L, "driver1"))
                .thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> bookingService.complete(
                7L, new TripCompletionDTO(42000L, 42125L), "driver1"));

        verify(bookingRepository).findForUpdateByIdAndDriverUsername(7L, "driver1");
        verifyNoInteractions(carRepository, appUserRepository);
    }

    @Test
    void overlappingBookingIsRejectedBeforeItIsSaved() {
        Car car = new Car("Volvo", "V60", "ZH 123456", 42000);
        when(carRepository.findForUpdateById(3L)).thenReturn(Optional.of(car));
        when(bookingRepository.existsOverlappingBooking(
                isNull(), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(true);

        assertThrows(BookingConflictException.class, () -> bookingService.book(
                new BookingFormDTO(3L, LocalDateTime.now().plusHours(1), LocalDateTime.now().plusHours(2)), "driver1"));

        verify(bookingRepository, never()).save(any());
        verifyNoInteractions(appUserRepository);
    }
}
