package ch.m223.drivehub.controller;

import ch.m223.drivehub.dto.DriverRankingDTO;
import ch.m223.drivehub.dto.TripDTO;
import ch.m223.drivehub.service.BookingService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final BookingService bookingService;

    public TripController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/mine")
    public List<TripDTO> getMine(Authentication authentication) {
        return bookingService.getMyTrips(authentication.getName());
    }

    @GetMapping("/leaderboard")
    public List<DriverRankingDTO> getRanking() {
        return bookingService.getRanking();
    }
}
