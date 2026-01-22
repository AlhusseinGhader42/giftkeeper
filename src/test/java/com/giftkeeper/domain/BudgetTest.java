package com.giftkeeper.domain;

import com.giftkeeper.app.BudgetService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BudgetTest {

    @Test
    void withinBudget_trueWhenSumIsUnderLimit() {
        BudgetService service = new BudgetService();

        var ideas = List.of(
                GiftIdea.create(UUID.randomUUID(), "A", null, BigDecimal.valueOf(10)),
                GiftIdea.create(UUID.randomUUID(), "B", null, BigDecimal.valueOf(15))); // total = 25

        var budget = Budget.of(BigDecimal.valueOf(50));

        assertTrue(service.withinBudget(budget, ideas));
    }

    @Test
    void withinBudget_falseWhenSumIsOverLimit() {
        BudgetService service = new BudgetService();

        var ideas = List.of(
                GiftIdea.create(UUID.randomUUID(), "A", null, BigDecimal.valueOf(40)),
                GiftIdea.create(UUID.randomUUID(), "B", null, BigDecimal.valueOf(20))); // total = 60

        var budget = Budget.of(BigDecimal.valueOf(50));

        assertFalse(service.withinBudget(budget, ideas));
    }

    @Test
    void withinBudget_trueWhenSumEqualsLimit() {
        BudgetService service = new BudgetService();

        var ideas = List.of(
                GiftIdea.create(UUID.randomUUID(), "A", null, BigDecimal.valueOf(30)),
                GiftIdea.create(UUID.randomUUID(), "B", null, BigDecimal.valueOf(20))); // total = 50

        var budget = Budget.of(BigDecimal.valueOf(50));

        assertTrue(service.withinBudget(budget, ideas));
    }
}
