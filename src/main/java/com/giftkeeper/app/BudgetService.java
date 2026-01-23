package com.giftkeeper.app;

import com.giftkeeper.domain.Budget;
import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.Money;
import com.giftkeeper.port.GiftIdeaRepositoryPort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class BudgetService {

    private final GiftIdeaRepositoryPort giftIdeas; // nullable when using no-arg constructor

    // For tests / pure calculations without repository
    public BudgetService() {
        this.giftIdeas = null;
    }

    // For application use (depends on repo)
    public BudgetService(GiftIdeaRepositoryPort giftIdeas) {
        this.giftIdeas = Objects.requireNonNull(giftIdeas, "giftIdeas must not be null");
    }

    /**
     * Returns true if total estimated costs of ideas <= budget limit.
     * Works whether Budget.limit() returns Money OR BigDecimal.
     */
    public boolean withinBudget(Budget budget, List<GiftIdea> ideas) {
        Objects.requireNonNull(budget, "budget must not be null");
        Objects.requireNonNull(ideas, "ideas must not be null");

        BigDecimal sum = ideas.stream()
                .map(i -> i.estimatedCost().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal limit = extractLimitAsBigDecimal(budget);

        return sum.compareTo(limit) <= 0;
    }

    /**
     * Optional helper for app usage.
     */
    public Money totalEstimatedCostForOccasion(UUID occasionId) {
        if (giftIdeas == null) {
            throw new IllegalStateException("BudgetService was created without repository");
        }
        Objects.requireNonNull(occasionId, "occasionId must not be null");

        BigDecimal sum = giftIdeas.findByOccasionId(occasionId).stream()
                .map(i -> i.estimatedCost().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Money.of(sum);
    }

    private static BigDecimal extractLimitAsBigDecimal(Budget budget) {
        // Budget is defined as: record Budget(BigDecimal limit)
        // So we can (and should) access it directly without reflection.
        return budget.limit();
    }
}