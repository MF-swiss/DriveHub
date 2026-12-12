package ch.m223.drivehub.controller;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.m223.drivehub.service.BookingService;

@WebMvcTest(BookingController.class)
@Import(ch.m223.drivehub.config.SecurityConfig.class)
class BookingAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @Test
    @WithMockUser(username = "driver1", roles = "DRIVER")
    void driverCannotSeeAllBookingsAndReceives403() throws Exception {
        mockMvc.perform(get("/api/bookings/all"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(bookingService);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminSeesAllBookings() throws Exception {
        when(bookingService.getAllBookings()).thenReturn(List.of());

        mockMvc.perform(get("/api/bookings/all"))
                .andExpect(status().isOk());
    }
        @Test
    @WithMockUser(username = "driver1", roles = "DRIVER")
    void driverCannotCancelBookingAndReceives403() throws Exception {
        mockMvc.perform(post("/api/bookings/1/cancel"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(bookingService);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanCancelBooking() throws Exception {
        mockMvc.perform(post("/api/bookings/1/cancel"))
                .andExpect(status().isOk());
    }
}