package ch.m223.drivehub.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ch.m223.drivehub.dto.BookingDTO;
import ch.m223.drivehub.dto.BookingFormDTO;
import ch.m223.drivehub.dto.TripCompletionDTO;
import ch.m223.drivehub.dto.TripDTO;
import ch.m223.drivehub.service.BookingService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/mine")
    public List<BookingDTO> getMine(Authentication authentication) {
        return bookingService.getMyBookings(authentication.getName());
    }
    
    @GetMapping("/all")
    public List<BookingDTO> getAll() {
        return bookingService.getAllBookings();
    }
    
    @PostMapping("/{id}/cancel")
    public BookingDTO cancel(@PathVariable Long id) {
        return bookingService.cancel(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingDTO book(@Valid @RequestBody BookingFormDTO form, Authentication authentication) {
        return bookingService.book(form, authentication.getName());
    }

    @PostMapping("/{id}/complete")
    public TripDTO complete(@PathVariable Long id, @Valid @RequestBody TripCompletionDTO form,
                            Authentication authentication) {
        return bookingService.complete(id, form, authentication.getName());
    }
}
