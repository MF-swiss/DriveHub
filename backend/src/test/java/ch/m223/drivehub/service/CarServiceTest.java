package ch.m223.drivehub.service;

import ch.m223.drivehub.dto.CarUpdateFormDTO;
import ch.m223.drivehub.exception.BookingConflictException;
import ch.m223.drivehub.model.Car;
import ch.m223.drivehub.repository.CarRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    @Test
    void staleAdminEditIsRejectedWithoutSaving() {
        Car car = mock(Car.class);
        when(car.getVersion()).thenReturn(3L);
        when(carRepository.findById(12L)).thenReturn(Optional.of(car));

        assertThrows(BookingConflictException.class, () -> carService.update(12L,
                new CarUpdateFormDTO("Volvo", "V60", "ZH 123456", 42000, 2L)));

        verify(car, never()).update("Volvo", "V60", "ZH 123456", 42000);
        verify(carRepository, never()).save(car);
    }
}
