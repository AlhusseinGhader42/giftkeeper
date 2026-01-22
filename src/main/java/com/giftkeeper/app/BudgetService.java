package com.giftkeeper.app;

import com.giftkeeper.domain.Budget;
import com.giftkeeper.domain.GiftIdea;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class BudgetService {

    public BigDecimal totalEstimatedCost(List<GiftIdea> ideas) {
        Objects.requireNonNull(ideas, "ideas must not be null");
        return ideas.stream()
                .map(GiftIdea::estimatedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean withinBudget(Budget budget, List<GiftIdea> ideas) {
        Objects.requireNonNull(budget, "budget must not be null");
        return totalEstimatedCost(ideas).compareTo(budget.limit()) <= 0;
    }
}
