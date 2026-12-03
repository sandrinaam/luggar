package com.example.luggar.user;

import com.example.luggar.common.exception.ConflictException;
import com.example.luggar.common.exception.DuplicateResourceException;
import com.example.luggar.common.exception.ForbiddenException;
import com.example.luggar.location.StorageLocationRepository;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.user.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {

    private final UserRepository userRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final ReservationRepository reservationRepository;

    public UserValidator(ReservationRepository reservationRepository, UserRepository userRepository, StorageLocationRepository storageLocationRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.storageLocationRepository = storageLocationRepository;
    }

    public void validateEmailIsUnique(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email " + email + " is already used.");
        }
    }

    public void validateCanBeDeleted(Long id) {
        if (storageLocationRepository.existsByOwnerId(id)) {
            throw new ConflictException("User has storage locations and cannot be deleted.");
        }

        if (reservationRepository.existsByClientId(id)) {
            throw new ConflictException("User has reservations and can not be deleted.");
        }
    }

    public void validateEmailIsUniqueForUpdate(User user, String newEmail) {
        if (!newEmail.equals(user.getEmail())) {
            validateEmailIsUnique(newEmail);
        }
    }

    public void validateRegistrationRole(Role role) {
        if (role == Role.ADMIN) {
            throw new ForbiddenException("Cannot register as admin.");
        }
    }

    public void validateAdminNotDeletingSelf(User user, Long currentUserId) {
        if (user.getRole() == Role.ADMIN && user.getId().equals(currentUserId)) {
            throw new ConflictException("Admin account cannot be deleted.");
        }
    }

}
