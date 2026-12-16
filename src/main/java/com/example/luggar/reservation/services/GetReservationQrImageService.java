package com.example.luggar.reservation.services;

import com.example.luggar.common.Query;
import com.example.luggar.reservation.QrCodeGenerator;
import com.example.luggar.reservation.Reservation;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.reservation.ReservationValidator;
import com.example.luggar.security.CurrentUser;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetReservationQrImageService implements Query<Long, byte[]> {

    private final ReservationRepository reservationRepository;
    private final QrCodeGenerator qrCodeGenerator;
    private final CurrentUser currentUser;
    private final ReservationValidator reservationValidator;

    public GetReservationQrImageService(CurrentUser currentUser, ReservationRepository reservationRepository, QrCodeGenerator qrCodeGenerator, ReservationValidator reservationValidator) {
        this.currentUser = currentUser;
        this.reservationRepository = reservationRepository;
        this.qrCodeGenerator = qrCodeGenerator;
        this.reservationValidator = reservationValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> execute(Long id) {
        Reservation reservation = reservationRepository.findReservationByIdOrThrow(id);
        reservationValidator.validateCanViewQr(reservation, currentUser.id());

        byte[] png = qrCodeGenerator.generatePng(reservation.getQrCode(), 300);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(png);

    }
}
