package com.example.luggar.support;

import com.example.luggar.location.dto.AvailabilityResponse;
import com.example.luggar.location.dto.StorageLocationResponse;
import com.example.luggar.location.services.GetAvailabilityService;
import com.example.luggar.location.services.GetStorageLocationsService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SupportToolsTest {

    private final GetStorageLocationsService locations = mock(GetStorageLocationsService.class);
    private final GetAvailabilityService availability = mock(GetAvailabilityService.class);
    private final SupportTools tools = new SupportTools(locations, availability);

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
}
