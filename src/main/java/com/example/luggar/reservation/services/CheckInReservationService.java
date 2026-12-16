package com.example.luggar.reservation.services;

import com.example.luggar.common.Command;
import com.example.luggar.common.exception.ConflictException;
import com.example.luggar.reservation.*;
import com.example.luggar.reservation.dto.ReservationResponse;
import com.example.luggar.reservation.enums.PaymentStatus;
import com.example.luggar.reservation.enums.ReservationStatus;
import com.example.luggar.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CheckInReservationService implements Command<Long, ReservationResponse> {
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final CurrentUser currentUser;
    private final ReservationValidator reservationValidator;

    public CheckInReservationService(CurrentUser currentUser, ReservationRepository reservationRepository, ReservationMapper reservationMapper, ReservationValidator reservationValidator) {
        this.currentUser = currentUser;
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.reservationValidator = reservationValidator;
    }

    @Override
    @Transactional
    public ResponseEntity<ReservationResponse> execute(Long id){
        Reservation reservation = reservationRepository.findReservationByIdOrThrow(id);
        reservationValidator.validateIsLocationOwner(reservation, currentUser.id());

        if(reservation.getReservationStatus() != ReservationStatus.PENDING){
            throw new ConflictException("Reservation with id " +id + " cannot be made active.");
        }

        if(reservation.getPaymentStatus() != PaymentStatus.PAID){
            throw new ConflictException("Reservation with id "+ id+ " must be paid before check-in.");
        }

        if (LocalDateTime.now().isBefore(
                reservation.getStartTime().minusMinutes(Constants.EARLY_CHECK_IN_MINUTES))) {
            throw new ConflictException("Check-in is possible at most "
                    + Constants.EARLY_CHECK_IN_MINUTES + " minutes before the start time.");
        }

        reservation.setReservationStatus(ReservationStatus.ACTIVE);

        return ResponseEntity.ok(reservationMapper.toResponse(reservation));
    }
}
