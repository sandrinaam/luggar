package com.example.luggar.user;

import com.example.luggar.common.exception.ConflictException;
import com.example.luggar.common.exception.DuplicateResourceException;
import com.example.luggar.common.exception.ForbiddenException;
import com.example.luggar.location.StorageLocationRepository;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.user.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserValidatorTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private StorageLocationRepository storageLocationRepository;
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private UserValidator validator;

    @Test
    @DisplayName("Used email can't be accepted")
    void duplicateEmail() {
        when(userRepository.existsByEmail("a@test.bg")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> validator.validateEmailIsUnique("a@test.bg"));
    }

    @Test
    @DisplayName("By editing with the same email there is no validation in the base")
    void sameEmailOnUpdate() {
        User user = new User();
        user.setEmail("a@test.bg");

        validator.validateEmailIsUniqueForUpdate(user, "a@test.bg");

        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("No access to register as admin")
    void cannotRegisterAsAdmin() {
        assertThrows(ForbiddenException.class, () -> validator.validateRegistrationRole(Role.ADMIN));
        assertDoesNotThrow(() -> validator.validateRegistrationRole(Role.CLIENT));
    }

    @Test
    @DisplayName("User with locations doesn't get deleted")
    void userWithLocationsCannotBeDeleted() {
        when(storageLocationRepository.existsByOwnerId(1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> validator.validateCanBeDeleted(1L));
    }

    @Test
    @DisplayName("User with reservations doesn't get deleted")
    void userWithReservationsCannotBeDeleted() {
        when(reservationRepository.existsByClientId(1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> validator.validateCanBeDeleted(1L));
    }

    @Test
    @DisplayName("Admin can not delete itself")
    void adminCannotDeleteSelf() {
        User admin = new User();
        admin.setId(1L);
        admin.setRole(Role.ADMIN);

        assertThrows(ConflictException.class, () -> validator.validateAdminNotDeletingSelf(admin, 1L));
    }
}
