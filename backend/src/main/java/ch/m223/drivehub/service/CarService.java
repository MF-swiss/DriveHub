package ch.m223.drivehub.service;

import ch.m223.drivehub.dto.CarDTO;
import ch.m223.drivehub.dto.CarFormDTO;
import ch.m223.drivehub.dto.CarUpdateFormDTO;
import ch.m223.drivehub.exception.CarNotFoundException;
import ch.m223.drivehub.exception.BookingConflictException;
import ch.m223.drivehub.model.Car;
import ch.m223.drivehub.repository.CarRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public List<CarDTO> getActiveCars() {
        return carRepository.findByActiveTrueOrderByIdAsc().stream().map(this::toDTO).toList();
    }

    public List<CarDTO> getAllCars() {
        return carRepository.findAllByOrderByIdAsc().stream().map(this::toDTO).toList();
    }

    @Transactional
    public CarDTO create(CarFormDTO form) {
        Car car = new Car(clean(form.make()), clean(form.model()), clean(form.licensePlate()), form.mileage());
        return toDTO(carRepository.save(car));
    }

    @Transactional
    public CarDTO update(Long id, CarUpdateFormDTO form) {
        Car car = carRepository.findById(id).orElseThrow(() -> new CarNotFoundException(id));
        if (!form.version().equals(car.getVersion())) {
            throw new BookingConflictException(
                    "Das Fahrzeug wurde inzwischen von jemand anderem geändert. Lade es neu und versuche es nochmals.");
        }
        if (form.mileage() < car.getMileage()) {
            throw new BookingConflictException("Der Kilometerstand darf nicht zurückgesetzt werden.");
        }
        car.update(clean(form.make()), clean(form.model()), clean(form.licensePlate()), form.mileage());
        return toDTO(carRepository.save(car));
    }

    @Transactional
    public void deactivate(Long id) {
        Car car = carRepository.findById(id).orElseThrow(() -> new CarNotFoundException(id));
        car.deactivate();
    }

    @Transactional
    public void activate(Long id) {
        Car car = carRepository.findById(id).orElseThrow(() -> new CarNotFoundException(id));
        car.activate();
    }

    private String clean(String value) {
        return value.trim();
    }

    private CarDTO toDTO(Car car) {
        return new CarDTO(car.getId(), car.getMake(), car.getModel(), car.getLicensePlate(), car.getMileage(),
                car.isActive(), car.getVersion());
    }
}
