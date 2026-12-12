package ch.m223.drivehub.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import ch.m223.drivehub.dto.AvailabilityDTO;
import ch.m223.drivehub.dto.LoginRequest;
import ch.m223.drivehub.dto.LoginResponse;
import ch.m223.drivehub.dto.AppUserDTO;
import ch.m223.drivehub.dto.RegisterRequest;
import ch.m223.drivehub.service.AppUserService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService appUserService;

    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/available")
    public AvailabilityDTO checkAvailable(@RequestParam String username) {
        return appUserService.checkAvailable(username);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AppUserDTO register(@Valid @RequestBody RegisterRequest request) {
        return appUserService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return appUserService.login(request);
    }
}
