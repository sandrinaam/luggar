package com.example.luggar.reservation;

import com.example.luggar.common.exception.ForbiddenException;
import com.example.luggar.location.StorageLocation;
import com.example.luggar.security.CurrentUser;
import com.example.luggar.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationValidatorTest {

    private static final long CLIENT = 1L;
    private static final long OWNER = 2L;
    private static final long STRANGER = 3L;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private ReservationValidator validator;

    private Reservation reservation;

    @BeforeEach
    void setUp() {
        User client = new User();
        client.setId(CLIENT);
        User owner = new User();
        owner.setId(OWNER);
        StorageLocation location = new StorageLocation();
        location.setOwner(owner);

        reservation = new Reservation();
        reservation.setClient(client);
        reservation.setStorageLocation(location);
    }

    @Test
    @DisplayName("Client and owner have access to reservation")
    void clientAndOwnerCanView() {
        assertDoesNotThrow(() -> validator.validateCanView(reservation, CLIENT));
        assertDoesNotThrow(() -> validator.validateCanView(reservation, OWNER));
    }

    @Test
    @DisplayName("Any other user can't see neither change the reservation")
    void strangerIsRejected() {
        assertThrows(ForbiddenException.class, () -> validator.validateCanView(reservation, STRANGER));
        assertThrows(ForbiddenException.class, () -> validator.validateCanCancel(reservation, STRANGER));
    }

    @Test
    @DisplayName("Admin has access")
    void adminHasAccess() {
        when(currentUser.isAdmin()).thenReturn(true);

        assertDoesNotThrow(() -> validator.validateCanView(reservation, STRANGER));
        assertDoesNotThrow(() -> validator.validateCanCancel(reservation, STRANGER));
    }

    @Test
    @DisplayName("Only client goes through the validation for client")
    void onlyClientIsClient() {
        assertDoesNotThrow(() -> validator.validateIsClient(reservation, CLIENT));
        assertThrows(ForbiddenException.class, () -> validator.validateIsClient(reservation, OWNER));
    }
}
