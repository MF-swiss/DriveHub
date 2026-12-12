package ch.m223.drivehub.service;

import java.util.Locale;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ch.m223.drivehub.dto.AvailabilityDTO;
import ch.m223.drivehub.dto.LoginRequest;
import ch.m223.drivehub.dto.LoginResponse;
import ch.m223.drivehub.dto.AppUserDTO;
import ch.m223.drivehub.dto.RegisterRequest;
import ch.m223.drivehub.exception.UsernameTakenException;
import ch.m223.drivehub.model.AppUser;
import ch.m223.drivehub.model.Role;
import ch.m223.drivehub.repository.AppUserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(normalize(request.username()))
                .orElseThrow(() -> new BadCredentialsException("Name oder Passwort stimmt nicht."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Name oder Passwort stimmt nicht.");
        }
        String token = tokenService.createToken(user);
        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }

    public AppUserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AppUserDTO register(RegisterRequest request) {

        String username = normalize(request.username());

        if (appUserRepository.existsByUsername(username)) {
            throw new UsernameTakenException(username);
        }

        String hash = passwordEncoder.encode(request.password());

        AppUser user = new AppUser(
                username,
                hash,
                Role.DRIVER
        );

        try {

            AppUser saved = appUserRepository.save(user);
            return toDTO(saved);

        } catch (DataIntegrityViolationException exception) {

            throw new UsernameTakenException(username);
        }
    }

    private AppUserDTO toDTO(AppUser user) {
        return new AppUserDTO(user.getId(), user.getUsername(), user.getRole().name());
    }

    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT); // "Driver1 " und "driver1" sind dieselbe Person
    }
        
    public AvailabilityDTO checkAvailable(String username) {
        boolean taken = appUserRepository.existsByUsername(normalize(username));
        return new AvailabilityDTO(!taken);
    }

}
