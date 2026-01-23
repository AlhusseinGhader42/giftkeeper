package com.giftkeeper.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BudgetTest {

    @Test
    void of_negative_throws() {
        assertThrows(IllegalArgumentException.class, () -> Budget.of(new BigDecimal("-0.01")));
    }

    @Test
    void constructor_null_throws() {
        assertThrows(NullPointerException.class, () -> new Budget(null));
    }

    @Test
    void allows_zeroBudget() {
        Budget b = Budget.of(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, b.limit());
    }

    @Test
    void allows_positiveBudget() {
        Budget b = Budget.of(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("100.00"), b.limit());
    }
}
