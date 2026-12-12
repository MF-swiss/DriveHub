package ch.m223.drivehub.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Embedded;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "car_bookings")
public class CarBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Car car;

    @ManyToOne(optional = false)
    private AppUser driver;

    private LocalDateTime scheduledStart;
    private LocalDateTime scheduledEnd;

    private Boolean cancelled = false;

    @Embedded
    private TripRecord tripRecord;

    protected CarBooking() {
    }

    public CarBooking(Car car, AppUser driver, LocalDateTime scheduledStart, LocalDateTime scheduledEnd) {
        this.car = car;
        this.driver = driver;
        this.scheduledStart = scheduledStart;
        this.scheduledEnd = scheduledEnd;
    }

    public Long getId() {
        return id;
    }

    public Car getCar() {
        return car;
    }

    public AppUser getDriver() {
        return driver;
    }

    public LocalDateTime getScheduledStart() {
        return scheduledStart;
    }

    public LocalDateTime getScheduledEnd() {
        return scheduledEnd;
    }

    public BookingStatus getStatus() {
        return tripRecord == null ? BookingStatus.BOOKED : BookingStatus.COMPLETED;
    }

    public boolean isCancelled() {
        return Boolean.TRUE.equals(cancelled);
    }

    public TripRecord getTripRecord() {
        return tripRecord;
    }

    public void complete(Instant recordedAt, long startMileage, long endMileage) {
        this.tripRecord = new TripRecord(recordedAt, startMileage, endMileage);
    }

    public void cancel() {
        this.cancelled = true;
    }
}
