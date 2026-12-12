package ch.m223.drivehub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.Instant;

@Embeddable
public class TripRecord {

    @Column(name = "trip_recorded_at")
    private Instant recordedAt;

    @Column(name = "trip_start_mileage")
    private Long startMileage;

    @Column(name = "trip_end_mileage")
    private Long endMileage;

    protected TripRecord() {
    }

    public TripRecord(Instant recordedAt, long startMileage, long endMileage) {
        this.recordedAt = recordedAt;
        this.startMileage = startMileage;
        this.endMileage = endMileage;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public long getStartMileage() {
        return startMileage;
    }

    public long getEndMileage() {
        return endMileage;
    }

    public long getDistanceKm() {
        return endMileage - startMileage;
    }
}
