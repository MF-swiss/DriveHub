package ch.m223.drivehub.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.m223.drivehub.dto.BookingDTO;
import ch.m223.drivehub.dto.BookingFormDTO;
import ch.m223.drivehub.dto.CarDTO;
import ch.m223.drivehub.dto.DriverRankingDTO;
import ch.m223.drivehub.dto.TripCompletionDTO;
import ch.m223.drivehub.dto.TripDTO;
import ch.m223.drivehub.exception.BookingConflictException;
import ch.m223.drivehub.exception.BookingNotFoundException;
import ch.m223.drivehub.exception.CarNotFoundException;
import ch.m223.drivehub.model.AppUser;
import ch.m223.drivehub.model.BookingStatus;
import ch.m223.drivehub.model.Car;
import ch.m223.drivehub.model.CarBooking;
import ch.m223.drivehub.repository.AppUserRepository;
import ch.m223.drivehub.repository.CarBookingRepository;
import ch.m223.drivehub.repository.CarRepository;

@Service
public class BookingService {

    private final CarRepository carRepository;
    private final CarBookingRepository bookingRepository;
    private final AppUserRepository appUserRepository;

    public BookingService(CarRepository carRepository, CarBookingRepository bookingRepository,
                          AppUserRepository appUserRepository) {
        this.carRepository = carRepository;
        this.bookingRepository = bookingRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public BookingDTO book(BookingFormDTO form, String username) {
        if (!form.scheduledEnd().isAfter(form.scheduledStart())
                || form.scheduledStart().isBefore(LocalDateTime.now())) {
            throw new BookingConflictException("Bitte wähle einen zukünftigen Zeitraum mit gültigem Ende.");
        }
        Car car = carRepository.findForUpdateById(form.carId())
                .orElseThrow(() -> new CarNotFoundException(form.carId()));
        if (!car.isActive()) {
            throw new BookingConflictException("Dieses Fahrzeug ist nicht mehr verfügbar.");
        }
        boolean overlaps = bookingRepository.existsOverlappingBooking(
                car.getId(), form.scheduledEnd(), form.scheduledStart());
        if (overlaps) {
            throw new BookingConflictException("Das Fahrzeug ist in diesem Zeitraum bereits gebucht.");
        }
        AppUser driver = appUserRepository.findByUsername(username).orElseThrow();
        return toDTO(bookingRepository.save(
                new CarBooking(car, driver, form.scheduledStart(), form.scheduledEnd())));
    }

    public List<BookingDTO> getMyBookings(String username) {
        return bookingRepository.findByDriverUsernameOrderByScheduledStartDesc(username).stream()
                .map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAllForAdmin().stream().map(this::toDTO).toList();
    }

    @Transactional
    public BookingDTO cancel(Long bookingId) {
        CarBooking booking = bookingRepository.findForUpdateById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        if (booking.isCancelled() || booking.getStatus() != BookingStatus.BOOKED
                || !booking.getScheduledStart().isAfter(LocalDateTime.now())) {
            throw new BookingConflictException("Nur zukünftige, noch offene Buchungen können storniert werden.");
        }
        booking.cancel();
        return toDTO(bookingRepository.save(booking));
    }

    @Transactional
    public TripDTO complete(Long bookingId, TripCompletionDTO form, String username) {
        CarBooking booking = bookingRepository.findForUpdateByIdAndDriverUsername(bookingId, username)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        if (booking.isCancelled() || booking.getStatus() != BookingStatus.BOOKED) {
            throw new BookingConflictException("Diese Buchung wurde bereits abgeschlossen.");
        }
        if (LocalDateTime.now().isBefore(booking.getScheduledStart())) {
            throw new BookingConflictException("Die Buchung hat noch nicht begonnen.");
        }
        Car car = carRepository.findForUpdateById(booking.getCar().getId())
                .orElseThrow(() -> new CarNotFoundException(booking.getCar().getId()));
        if (form.endMileage() < form.startMileage()) {
            throw new BookingConflictException("Der Endkilometerstand darf nicht kleiner als der Startkilometerstand sein.");
        }
        if (form.startMileage() != car.getMileage()) {
            throw new BookingConflictException(
                    "Der Startkilometerstand stimmt nicht mit dem aktuellen Fahrzeugstand überein. Bitte aktualisieren.");
        }

        Instant now = Instant.now();
        booking.complete(now, form.startMileage(), form.endMileage());
        car.updateMileage(form.endMileage());
        CarBooking savedBooking = bookingRepository.save(booking);
        return toTripDTO(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<TripDTO> getMyTrips(String username) {
        return bookingRepository.findCompletedTripsByDriverUsername(username).stream()
                .map(this::toTripDTO).toList();
    }

    public List<DriverRankingDTO> getRanking() {
        return bookingRepository.findDriverRanking();
    }

    private BookingDTO toDTO(CarBooking booking) {
        Car car = booking.getCar();
        CarDTO carDTO = new CarDTO(car.getId(), car.getMake(), car.getModel(), car.getLicensePlate(),
                car.getMileage(), car.isActive(), car.getVersion());
        return new BookingDTO(booking.getId(), booking.getDriver().getUsername(), carDTO,
                booking.getScheduledStart(), booking.getScheduledEnd(),
                booking.isCancelled() ? "CANCELLED" : booking.getStatus().name());
    }

    private TripDTO toTripDTO(CarBooking booking) {
        Car car = booking.getCar();
        var trip = booking.getTripRecord();
        return new TripDTO(booking.getId(), booking.getDriver().getUsername(), car.getMake(), car.getModel(),
                car.getLicensePlate(), trip.getRecordedAt(),
                trip.getStartMileage(), trip.getEndMileage(), trip.getDistanceKm());
    }
}
