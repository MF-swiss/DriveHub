package ch.m223.quiz.service;

import java.util.Locale;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ch.m223.quiz.dto.AvailabilityDTO;
import ch.m223.quiz.dto.LoginRequest;
import ch.m223.quiz.dto.LoginResponse;
import ch.m223.quiz.dto.ProfileDTO;
import ch.m223.quiz.dto.AppUserDTO;
import ch.m223.quiz.dto.RegisterRequest;
import ch.m223.quiz.exception.UsernameTakenException;
import ch.m223.quiz.model.AppUser;
import ch.m223.quiz.model.PlayerStats;
import ch.m223.quiz.model.Role;
import ch.m223.quiz.repository.AppUserRepository;
import ch.m223.quiz.repository.PlayerStatsRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final PlayerStatsRepository playerStatsRepository;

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
            TokenService tokenService,
            PlayerStatsRepository playerStatsRepository) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.playerStatsRepository = playerStatsRepository;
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
                Role.PLAYER
        );

        try {

            AppUser saved = appUserRepository.save(user);

            playerStatsRepository.save(
                    new PlayerStats(saved)
            );

            return toDTO(saved);

        } catch (DataIntegrityViolationException exception) {

            throw new UsernameTakenException(username);
        }
    }

    private AppUserDTO toDTO(AppUser user) {
        return new AppUserDTO(user.getId(), user.getUsername(), user.getRole().name());
    }

    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT); // "Lea " und "lea" sind dieselbe Person
    }
        
    public AvailabilityDTO checkAvailable(String username) {
        boolean taken = appUserRepository.existsByUsername(normalize(username));
        return new AvailabilityDTO(!taken);
    }

    public List<AppUserDTO> getAllUsers() {
        return appUserRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public ProfileDTO getProfile(String username) {

        AppUser user = appUserRepository
                .findByUsername(username)
                .orElseThrow();

        PlayerStats stats = playerStatsRepository
                .findByPlayer(user)
                .orElseGet(() -> new PlayerStats(user));

        return new ProfileDTO(
                user.getUsername(),
                user.getRole().name(),
                stats.getGamesPlayed(),
                stats.getBestScore(),
                stats.getTotalScore()
        );
    }
}
