package com.example.luggar.reservation.services;

import com.example.luggar.common.Query;
import com.example.luggar.location.StorageLocation;
import com.example.luggar.location.StorageLocationRepository;
import com.example.luggar.reservation.ReservationMapper;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.reservation.ReservationValidator;
import com.example.luggar.reservation.dto.ReservationResponse;
import com.example.luggar.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetLocationReservationsService implements Query<Long, List<ReservationResponse>> {

    private final ReservationMapper reservationMapper;

    private final StorageLocationRepository storageLocationRepository;

    private final ReservationRepository reservationRepository;

    private final CurrentUser currentUser;

    private final ReservationValidator reservationValidator;

    public GetLocationReservationsService(CurrentUser currentUser, ReservationMapper reservationMapper, StorageLocationRepository storageLocationRepository, ReservationRepository reservationRepository, ReservationValidator reservationValidator) {
        this.currentUser = currentUser;
        this.reservationMapper = reservationMapper;
        this.storageLocationRepository = storageLocationRepository;
        this.reservationRepository = reservationRepository;
        this.reservationValidator = reservationValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<ReservationResponse>> execute(Long locationId){
        StorageLocation location = storageLocationRepository.findStorageLocationByIdOrThrow(locationId);
        reservationValidator.validateIsLocationOwner(location, currentUser.id());

        List<ReservationResponse> reservations = reservationRepository.findByStorageLocationId(locationId)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(reservations);
    }
}
