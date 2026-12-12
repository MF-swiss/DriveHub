package ch.m223.drivehub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "cars")
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String make;
    private String model;

    @Column(unique = true, nullable = false)
    private String licensePlate;

    private long mileage;
    private boolean active = true;

    @Version
    private Long version;

    protected Car() {
    }

    public Car(String make, String model, String licensePlate, long mileage) {
        this.make = make;
        this.model = model;
        this.licensePlate = licensePlate;
        this.mileage = mileage;
    }

    public Long getId() {
        return id;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public long getMileage() {
        return mileage;
    }

    public boolean isActive() {
        return active;
    }

    public Long getVersion() {
        return version;
    }

    public void update(String make, String model, String licensePlate, long mileage) {
        this.make = make;
        this.model = model;
        this.licensePlate = licensePlate;
        this.mileage = mileage;
    }

    public void updateMileage(long mileage) {
        this.mileage = mileage;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}
