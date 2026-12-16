package com.example.luggar.reservation;

import com.example.luggar.item.Item;
import com.example.luggar.item.enums.ItemType;
import com.example.luggar.location.StorageLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator(new BigDecimal("1.5"));

    private static Reservation reservation(long minutes, ItemType... types) {
        StorageLocation location = new StorageLocation();
        location.setBasePrice(new BigDecimal("10.00"));

        Reservation reservation = new Reservation();
        reservation.setStorageLocation(location);
        reservation.setStartTime(LocalDateTime.of(2030, 1, 10, 10, 0));
        reservation.setEndTime(reservation.getStartTime().plusMinutes(minutes));
        for (ItemType type : types) {
            Item item = new Item();
            item.setItemType(type);
            reservation.addItem(item);
        }
        return reservation;
    }

    @ParameterizedTest(name = "{0} минути -> {1}")
    @CsvSource({"60, 10.00", "1440, 10.00", "1441, 20.00", "2880, 20.00"})
    @DisplayName("Every day that had begun is charged as a whole day")
    void startedDayIsCharged(long minutes, BigDecimal expected) {
        assertEquals(expected, calculator.calculate(reservation(minutes, ItemType.SUITCASE)));
    }

    @Test
    @DisplayName("Luggage coefficient doesn't get summed")
    void coefficientsAreSummed() {
        Reservation reservation = reservation(60, ItemType.BAG, ItemType.SUITCASE, ItemType.ODD_SIZED);

        assertEquals(new BigDecimal("30.00"), calculator.calculate(reservation));
    }

    @Test
    @DisplayName("Service fee has two floating point numbers")
    void serviceFeeHasTwoDecimals() {
        assertEquals(new BigDecimal("1.50"), calculator.serviceFee());
    }
}
