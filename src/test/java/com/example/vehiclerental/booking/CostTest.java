package com.example.vehiclerental.booking;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CostTest {
    private final LocalDate day = LocalDate.of(2027, 1, 10);

    @Test
    void chargesBothDays() {
        assertEquals(new BigDecimal("3000"), BookingService.cost(new BigDecimal("1000"), day, day.plusDays(2)));
    }

    @Test
    void rejectsReversedDates() {
        assertThrows(RuntimeException.class,
                () -> BookingService.cost(BigDecimal.ONE, day, day.minusDays(1)));
    }
}
