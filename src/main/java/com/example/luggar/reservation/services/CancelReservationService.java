package com.example.luggar.reservation.services;

import com.example.luggar.common.Command;
import com.example.luggar.common.exception.ConflictException;
import com.example.luggar.reservation.Reservation;
import com.example.luggar.reservation.ReservationMapper;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.reservation.ReservationValidator;
import com.example.luggar.reservation.dto.ReservationResponse;
import com.example.luggar.reservation.enums.PaymentStatus;
import com.example.luggar.reservation.enums.ReservationStatus;
import com.example.luggar.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CancelReservationService implements Command<Long, ReservationResponse> {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final CurrentUser currentUser;
    private final ReservationValidator reservationValidator;

    public CancelReservationService(CurrentUser currentUser, ReservationRepository reservationRepository, ReservationMapper reservationMapper, ReservationValidator reservationValidator) {
        this.currentUser = currentUser;
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.reservationValidator = reservationValidator;
    }

    @Override
    @Transactional
    public ResponseEntity<ReservationResponse> execute(Long id){

        Reservation reservation = reservationRepository.findReservationByIdOrThrow(id);
        reservationValidator.validateCanCancel(reservation, currentUser.id());

        if (reservation.getReservationStatus() == ReservationStatus.CANCELLED
                || reservation.getReservationStatus() == ReservationStatus.COMPLETED){
            throw new ConflictException("Reservation with id " +id + " cannot be cancelled.");
        }

        reservation.setReservationStatus(ReservationStatus.CANCELLED);
        if (reservation.getPaymentStatus() == PaymentStatus.PENDING){
            reservation.setPaymentStatus(PaymentStatus.CANCELLED);
        }

        return ResponseEntity.ok(reservationMapper.toResponse(reservation));
    }
}
