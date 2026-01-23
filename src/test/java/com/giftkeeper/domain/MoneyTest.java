package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void zero_returnsNormalizedZeroWithTwoDecimals() {
        Money z = Money.zero();
        assertNotNull(z);
        assertEquals(new BigDecimal("0.00"), z.amount());
    }

    @Test
    void of_normalizesScaleToTwoDecimals_halfUp() {
        Money m1 = Money.of(new BigDecimal("10"));
        assertEquals(new BigDecimal("10.00"), m1.amount());

        Money m2 = Money.of(new BigDecimal("10.1"));
        assertEquals(new BigDecimal("10.10"), m2.amount());

        Money m3 = Money.of(new BigDecimal("10.129"));
        assertEquals(new BigDecimal("10.13"), m3.amount()); // HALF_UP
    }

    @Test
    void constructor_rejectsNull() {
        assertThrows(NullPointerException.class, () -> new Money(null));
    }

    @Test
    void constructor_rejectsNegative() {
        assertThrows(IllegalArgumentException.class, () -> Money.of(new BigDecimal("-0.01")));
    }
}
