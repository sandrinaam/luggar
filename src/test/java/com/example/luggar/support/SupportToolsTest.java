package com.example.luggar.support;

import com.example.luggar.location.dto.AvailabilityResponse;
import com.example.luggar.location.dto.StorageLocationResponse;
import com.example.luggar.location.services.GetAvailabilityService;
import com.example.luggar.location.services.GetStorageLocationsService;
import com.example.luggar.reservation.dto.ReservationResponse;
import com.example.luggar.reservation.enums.PaymentStatus;
import com.example.luggar.reservation.enums.ReservationStatus;
import com.example.luggar.reservation.services.GetClientReservationsService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SupportToolsTest {

    private final GetStorageLocationsService locations = mock(GetStorageLocationsService.class);
    private final GetAvailabilityService availability = mock(GetAvailabilityService.class);
    private final GetClientReservationsService clientReservations = mock(GetClientReservationsService.class);
    private final SupportTools tools = new SupportTools(locations, availability, clientReservations);

    @Test
    void checkAvailabilityParsesDatesAndReturnsFreeSpace() {
        when(availability.execute(1L,
                LocalDateTime.of(2026, 12, 22, 10, 0),
                LocalDateTime.of(2026, 12, 22, 14, 0)))
                .thenReturn(ResponseEntity.ok(new AvailabilityResponse(10, 4)));

        AvailabilityResponse result = tools.checkAvailability(1L, "2026-12-22T10:00", "2026-12-22T14:00");

        assertThat(result.capacity()).isEqualTo(10);
        assertThat(result.freeSpace()).isEqualTo(4);
    }

    @Test
    void checkAvailabilityRejectsBadDates() {
        assertThatThrownBy(() -> tools.checkAvailability(1L, "tomorrow", "later"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void listLocationsHidesOwnerAndPrice() {
        when(locations.execute(null)).thenReturn(ResponseEntity.ok(List.of(
                new StorageLocationResponse(1L, "Central Station", "1 Main St", 10, 99L, new BigDecimal("5.00")))));

        List<SupportTools.LocationInfo> result = tools.listLocations();

        assertThat(result).containsExactly(
                new SupportTools.LocationInfo(1L, "Central Station", "1 Main St", 10));
    }

    @Test
    void getMyReservationsReturnsOwnReservationsWithoutQrCode() {
        var reservation = new ReservationResponse(7L,
                LocalDateTime.of(2026, 12, 23, 10, 0), LocalDateTime.of(2026, 12, 23, 14, 0),
                new BigDecimal("10.00"), new BigDecimal("1.50"), new BigDecimal("11.50"),
                ReservationStatus.PENDING, PaymentStatus.PENDING, "secret-qr", List.of(), 42L, 3L);
        when(clientReservations.execute(42L)).thenReturn(ResponseEntity.ok(List.of(reservation)));

        SupportTools.MyReservationsResult result =
                tools.getMyReservations(new ToolContext(Map.of("userId", 42L)));

        assertThat(result.reservations()).hasSize(1);
        assertThat(result.reservations().get(0).reservationId()).isEqualTo(7L);
        assertThat(result.toString()).doesNotContain("secret-qr");
    }

    @Test
    void getMyReservationsTellsGuestsToLogIn() {
        SupportTools.MyReservationsResult result = tools.getMyReservations(new ToolContext(Map.of()));

        assertThat(result.reservations()).isEmpty();
        assertThat(result.message()).contains("not logged in");
    }
}
