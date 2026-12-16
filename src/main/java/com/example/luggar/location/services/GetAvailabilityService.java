package com.example.luggar.location.services;

import com.example.luggar.common.exception.BadRequestException;
import com.example.luggar.location.StorageLocation;
import com.example.luggar.location.StorageLocationRepository;
import com.example.luggar.location.dto.AvailabilityResponse;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.reservation.availability.AvailabilityCalculator;
import com.example.luggar.reservation.availability.TimeSlot;
import com.example.luggar.reservation.enums.ReservationStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GetAvailabilityService {

    private final StorageLocationRepository storageLocationRepository;
    private final ReservationRepository reservationRepository;
    private final AvailabilityCalculator availabilityCalculator;

    public GetAvailabilityService(StorageLocationRepository storageLocationRepository,
                                  ReservationRepository reservationRepository,
                                  AvailabilityCalculator availabilityCalculator) {
        this.storageLocationRepository = storageLocationRepository;
        this.reservationRepository = reservationRepository;
        this.availabilityCalculator = availabilityCalculator;
    }

    @Transactional(readOnly = true)
    public ResponseEntity<AvailabilityResponse> execute(Long locationId, LocalDateTime from, LocalDateTime to) {
        if (!to.isAfter(from)) {
            throw new BadRequestException("End time must be after start time.");
        }

        StorageLocation location = storageLocationRepository.findStorageLocationByIdOrThrow(locationId);

        List<TimeSlot> existing = reservationRepository.findByStorageLocationId(locationId).stream()
                .filter(r -> r.getReservationStatus() == ReservationStatus.PENDING
                        || r.getReservationStatus() == ReservationStatus.ACTIVE)
                .map(r -> new TimeSlot(r.getStartTime(), r.getEndTime(), r.getItems().size()))
                .toList();

        int free = location.getCapacity() - availabilityCalculator.peakOccupancy(existing, from, to);

        return ResponseEntity.ok(new AvailabilityResponse(location.getCapacity(), Math.max(free, 0)));
    }
}
