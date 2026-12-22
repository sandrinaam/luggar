package com.example.luggar.support;

import com.example.luggar.location.dto.AvailabilityResponse;
import com.example.luggar.location.services.GetAvailabilityService;
import com.example.luggar.location.services.GetStorageLocationsService;
import com.example.luggar.reservation.enums.PaymentStatus;
import com.example.luggar.reservation.enums.ReservationStatus;
import com.example.luggar.reservation.services.GetClientReservationsService;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
public class SupportTools {

    public record MyReservation(Long reservationId, Long locationId, LocalDateTime startTime,
                                LocalDateTime endTime, ReservationStatus status,
                                PaymentStatus paymentStatus, BigDecimal totalPrice){}

    public record MyReservationsResult(String message, List<MyReservation> reservations){}

    public record LocationInfo(Long id, String name, String address, Integer capacity){}

    private final GetClientReservationsService getClientReservationsService;
    private final GetStorageLocationsService getStorageLocationsService;
    private final GetAvailabilityService getAvailabilityService;

    public SupportTools(GetStorageLocationsService getStorageLocationsService,
                        GetAvailabilityService getAvailabilityService,
                        GetClientReservationsService getClientReservationsService) {
        this.getStorageLocationsService = getStorageLocationsService;
        this.getAvailabilityService = getAvailabilityService;
        this.getClientReservationsService = getClientReservationsService;
    }

    @Tool(description = "List the reservations of the customer who is chatting right now: id, location id, "
            + "period, status, payment status and total price. Works only for logged-in customers. "
            + "Use listLocations to find the location name from its id.")
    public MyReservationsResult getMyReservations(ToolContext toolContext){
        if (!(toolContext.getContext().get("userId") instanceof Long userId)) {
            return new MyReservationsResult(
                    "The customer is not logged in. Ask them to log in to see their reservations.",
                    List.of());
        }
        List<MyReservation> reservations = getClientReservationsService.execute(userId).getBody().stream()
                .map(r -> new MyReservation(r.reservationId(), r.storageLocationId(), r.startTime(),
                        r.endTime(), r.reservationStatus(), r.paymentStatus(), r.totalPrice()))
                .toList();
        return new MyReservationsResult(
                reservations.isEmpty() ? "The customer has no reservations." : "OK",
                reservations);
    }

    @Tool(description = "Get the current date and time. Use it to understand words like today or tomorrow.")
    public String getCurrentDateTime(){
        return LocalDateTime.now().toString();
    }

    @Tool(description = "List all storage locations with their id, name, address and capacity.")
    public List<LocationInfo> listLocations(){
        return getStorageLocationsService.execute(null).getBody().stream()
                .map(l -> new LocationInfo(l.storageId(), l.name(), l.address(), l.capacity()))
                .toList();
    }

    @Tool(description = "Check how many luggage places are free at a storage location for a time period. "
            + "Each luggage item (bag, suitcase or odd-sized item) takes one place.")
    public AvailabilityResponse checkAvailability(
            @ToolParam(description = "The id of the location, taken from listLocations") Long locationId,
            @ToolParam(description = "Start of the period in ISO-8601 format, for example 2026-12-22T10:00") String from,
            @ToolParam(description = "End of the period in ISO-8601 format, for example 2026-12-22T14:00") String to) {
        LocalDateTime start;
        LocalDateTime end;
        try {
            start = LocalDateTime.parse(from);
            end = LocalDateTime.parse(to);
        } catch (DateTimeParseException e){
            throw new IllegalArgumentException("Dates must be in ISO-8601 format, for example 2026-12-22T10:00.");
        }
        return getAvailabilityService.execute(locationId, start, end).getBody();
    }

}
