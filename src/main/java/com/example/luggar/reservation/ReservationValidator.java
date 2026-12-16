package com.example.luggar.reservation;

import com.example.luggar.common.exception.ForbiddenException;
import com.example.luggar.location.StorageLocation;
import com.example.luggar.security.CurrentUser;
import org.springframework.stereotype.Component;

@Component
public class ReservationValidator {

    private final CurrentUser currentUser;

    public ReservationValidator(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    public void validateIsClient(Reservation reservation, Long userId) {
        if (!reservation.getClient().getId().equals(userId)) {
            throw new ForbiddenException("This reservation does not belong to you.");
        }
    }

    public void validateCanViewQr(Reservation reservation, Long userId) {
        if (currentUser.isAdmin()) {
            return;
        }
        validateIsClient(reservation, userId);
    }

    public void validateIsLocationOwner(Reservation reservation, Long userId) {
        validateIsLocationOwner(reservation.getStorageLocation(), userId);
    }

    public void validateIsLocationOwner(StorageLocation location, Long userId) {
        if (currentUser.isAdmin()) {
            return;
        }

        if (!location.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You are not the owner of this storage location.");
        }
    }

    public void validateCanView(Reservation reservation, Long userId) {
        if (currentUser.isAdmin()) {
            return;
        }

        boolean isClient = reservation.getClient().getId().equals(userId);
        boolean isOwner = reservation.getStorageLocation().getOwner().getId().equals(userId);

        if (!isClient && !isOwner) {
            throw new ForbiddenException("You don't have access to this reservation.");
        }
    }

    public void validateCanCancel(Reservation reservation, Long userId) {
        if (currentUser.isAdmin()) {
            return;
        }
        boolean isClient = reservation.getClient().getId().equals(userId);
        boolean isOwner = reservation.getStorageLocation().getOwner().getId().equals(userId);
        if (!isClient && !isOwner) {
            throw new ForbiddenException("You can't cancel this reservation.");
        }
    }

}
