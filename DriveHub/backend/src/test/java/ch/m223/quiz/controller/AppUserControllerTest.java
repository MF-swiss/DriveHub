package ch.m223.quiz.controller;

import ch.m223.quiz.config.SecurityConfig;
import ch.m223.quiz.dto.AppUserDTO;
import ch.m223.quiz.service.AppUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(AppUserController.class)
@Import(SecurityConfig.class)
class AppUserControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private AppUserService appUserService;

    @Test
    void getAllUsersWithoutTokenReturns401() {
        assertThat(mvc.get().uri("/api/users"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
            
    }

    @Test
    void getAllUsersAsPlayerClaimReturns403() {
        assertThat(mvc.get().uri("/api/users")
                .with(jwt().jwt(token -> token.claim("role", "PLAYER"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void getAllUsersAsPlayerAuthorityReturns403() {
        assertThat(mvc.get().uri("/api/users")
                .with(jwt().authorities(
                        new SimpleGrantedAuthority("ROLE_PLAYER"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void getAllUsersAsAdminAuthorityReturns200() {
        when(appUserService.getAllUsers()).thenReturn(List.of(new AppUserDTO(1L, "admin", "ADMIN")));

        assertThat(mvc.get().uri("/api/users")
                .with(jwt().authorities(
                        new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .hasStatus(HttpStatus.OK)
                .bodyJson().extractingPath("$[0].username").isEqualTo("admin");
    }
}