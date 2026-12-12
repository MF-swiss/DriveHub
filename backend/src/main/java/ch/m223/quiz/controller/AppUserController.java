package ch.m223.quiz.controller;

import ch.m223.quiz.dto.AppUserDTO;
import ch.m223.quiz.dto.ProfileDTO;
import ch.m223.quiz.service.AppUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AppUserDTO> getAllUsers() {
        return appUserService.getAllUsers();
    }

    @GetMapping("/me")
    public ProfileDTO getProfile(
            Authentication authentication) {

        return appUserService.getProfile(
                authentication.getName()
        );
    }
}