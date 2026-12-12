package ch.m223.drivehub.controller;

import ch.m223.drivehub.service.CarService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CarController.class)
@Import(ch.m223.drivehub.config.SecurityConfig.class)
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarService carService;

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "driver1", roles = "DRIVER")
    void driverCannotCreateVehicleAndReceives403() throws Exception {
        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"make":"Volvo","model":"V60","licensePlate":"ZH 123456","mileage":42000}
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(carService);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void duplicateVehicleDataReturns409() throws Exception {
        when(carService.create(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"make":"Volvo","model":"V60","licensePlate":"ZH 123456","mileage":42000}
                                """))
                .andExpect(status().isConflict());
    }
}
