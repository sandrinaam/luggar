package com.example.luggar.reservation;

import com.example.luggar.item.Item;
import com.example.luggar.item.enums.ItemType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

import static com.example.luggar.reservation.Constants.MINUTES_PER_DAY;

@Component
public class PriceCalculator {

    private final BigDecimal serviceFee;

    public PriceCalculator(@Value("${luggar.service-fee}") BigDecimal serviceFee) {
        this.serviceFee = serviceFee;
    }

    public BigDecimal calculate(Reservation reservation){
        BigDecimal basePrice = reservation.getStorageLocation().getBasePrice();
        long days = calculateDays(reservation);

        BigDecimal coefficientsSum = reservation.getItems().stream()
                .map(Item::getItemType)
                .map(ItemType::getCoefficient)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return basePrice
                .multiply(coefficientsSum)
                .multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal serviceFee() {
        return serviceFee.setScale(2, RoundingMode.HALF_UP);
    }

    private long calculateDays(Reservation reservation){
        long minutes = Duration.between(reservation.getStartTime(), reservation.getEndTime()).toMinutes();
        long days = (minutes + MINUTES_PER_DAY - 1) / MINUTES_PER_DAY;
        return Math.max(days, 1);
    }
}
