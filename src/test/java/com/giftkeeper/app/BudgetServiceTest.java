package com.giftkeeper.app;

import com.giftkeeper.domain.Budget;
import com.giftkeeper.domain.GiftIdea;
import com.giftkeeper.domain.Money;
import com.giftkeeper.port.GiftIdeaRepositoryPort;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BudgetServiceTest {

    // -------------------------
    // Helpers
    // -------------------------

    /**
     * Creates a Budget instance regardless of whether Budget.limit() is Money or
     * BigDecimal,
     * and regardless of constructor shape (extra fields like id/personId/etc).
     *
     * Strategy:
     * 1) Try common factories: Budget.of(Money) or Budget.of(BigDecimal)
     * 2) Otherwise use first public constructor and build dummy args.
     */
    private static Budget newBudget(BigDecimal limit) {
        Objects.requireNonNull(limit);

        // Try static factories if present
        Budget byFactory = tryFactories(limit);
        if (byFactory != null)
            return byFactory;

        // Fallback: try constructors
        try {
            Constructor<?>[] ctors = Budget.class.getConstructors();
            if (ctors.length == 0) {
                throw new IllegalStateException("Budget has no public constructors and no usable factory method.");
            }

            // Pick the "best" ctor: the one that contains Money/BigDecimal parameter
            Constructor<?> best = ctors[0];
            for (Constructor<?> c : ctors) {
                if (containsType(c.getParameterTypes(), Money.class)
                        || containsType(c.getParameterTypes(), BigDecimal.class)) {
                    best = c;
                    break;
                }
            }

            Class<?>[] paramTypes = best.getParameterTypes();
            Object[] args = new Object[paramTypes.length];

            for (int i = 0; i < paramTypes.length; i++) {
                Class<?> t = paramTypes[i];

                if (t.equals(BigDecimal.class)) {
                    args[i] = limit;
                } else if (t.equals(Money.class)) {
                    args[i] = Money.of(limit);
                } else {
                    args[i] = dummyValueFor(t);
                }
            }

            return (Budget) best.newInstance(args);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create Budget via reflection. Please share Budget.java if this persists.", e);
        }
    }

    private static boolean containsType(Class<?>[] types, Class<?> target) {
        for (Class<?> t : types) {
            if (t.equals(target))
                return true;
        }
        return false;
    }

    private static Budget tryFactories(BigDecimal limit) {
        try {
            // Budget.of(Money)
            try {
                Method m = Budget.class.getMethod("of", Money.class);
                return (Budget) m.invoke(null, Money.of(limit));
            } catch (NoSuchMethodException ignored) {
                /* keep trying */ }

            // Budget.of(BigDecimal)
            try {
                Method m = Budget.class.getMethod("of", BigDecimal.class);
                return (Budget) m.invoke(null, limit);
            } catch (NoSuchMethodException ignored) {
                /* keep trying */ }

            // Budget.create(Money)
            try {
                Method m = Budget.class.getMethod("create", Money.class);
                return (Budget) m.invoke(null, Money.of(limit));
            } catch (NoSuchMethodException ignored) {
                /* keep trying */ }

            // Budget.create(BigDecimal)
            try {
                Method m = Budget.class.getMethod("create", BigDecimal.class);
                return (Budget) m.invoke(null, limit);
            } catch (NoSuchMethodException ignored) {
                /* keep trying */ }

        } catch (Exception e) {
            // If a factory exists but fails because of extra invariants, we'll fallback to
            // constructor path
            return null;
        }
        return null;
    }

    /**
     * Produces a best-effort non-null dummy for unknown constructor params.
     * Covers common domain types and primitives.
     */
    private static Object dummyValueFor(Class<?> t) throws Exception {
        if (t.equals(UUID.class))
            return UUID.randomUUID();
        if (t.equals(String.class))
            return "dummy";
        if (t.equals(int.class) || t.equals(Integer.class))
            return 1;
        if (t.equals(long.class) || t.equals(Long.class))
            return 1L;
        if (t.equals(boolean.class) || t.equals(Boolean.class))
            return false;
        if (t.equals(LocalDate.class))
            return LocalDate.of(2026, 1, 1);

        // If it looks like an "Id" record/class with newId() or of(UUID)
        // e.g. PersonId.newId(), OccasionId.of(UUID), etc.
        try {
            Method newId = t.getMethod("newId");
            return newId.invoke(null);
        } catch (NoSuchMethodException ignored) {
        }

        try {
            Method of = t.getMethod("of", UUID.class);
            return of.invoke(null, UUID.randomUUID());
        } catch (NoSuchMethodException ignored) {
        }

        // If it's an enum -> first constant
        if (t.isEnum()) {
            Object[] constants = t.getEnumConstants();
            if (constants != null && constants.length > 0)
                return constants[0];
        }

        // Last resort: no-arg constructor
        try {
            Constructor<?> c = t.getConstructor();
            return c.newInstance();
        } catch (NoSuchMethodException ignored) {
        }

        // If we can't build something meaningful, throw to expose the type
        throw new IllegalStateException("Don't know how to create dummy value for type: " + t.getName());
    }

    private static GiftIdea idea(UUID occasionId, BigDecimal cost) {
        return GiftIdea.create(occasionId, "Item", null, cost);
    }

    // -------------------------
    // Tests: constructors
    // -------------------------

    @Test
    void noArgConstructor_allowsPureCalculations_butNoRepo() {
        BudgetService s = new BudgetService();
        assertNotNull(s);
    }

    @Test
    void repoConstructor_requiresNonNullRepo() {
        assertThrows(NullPointerException.class, () -> new BudgetService(null));
    }

    // -------------------------
    // Tests: withinBudget
    // -------------------------

    @Test
    void withinBudget_true_whenSumLessThanLimit() {
        BudgetService s = new BudgetService();

        Budget b = newBudget(new BigDecimal("100.00"));
        UUID occ = UUID.randomUUID();
        List<GiftIdea> ideas = List.of(
                idea(occ, new BigDecimal("10.00")),
                idea(occ, new BigDecimal("20.50")));

        assertTrue(s.withinBudget(b, ideas));
    }

    @Test
    void withinBudget_true_whenSumEqualsLimit_boundary() {
        BudgetService s = new BudgetService();

        Budget b = newBudget(new BigDecimal("30.50"));
        UUID occ = UUID.randomUUID();
        List<GiftIdea> ideas = List.of(
                idea(occ, new BigDecimal("10.00")),
                idea(occ, new BigDecimal("20.50")));

        assertTrue(s.withinBudget(b, ideas), "sum == limit should be within budget");
    }

    @Test
    void withinBudget_false_whenSumGreaterThanLimit() {
        BudgetService s = new BudgetService();

        Budget b = newBudget(new BigDecimal("30.49"));
        UUID occ = UUID.randomUUID();
        List<GiftIdea> ideas = List.of(
                idea(occ, new BigDecimal("10.00")),
                idea(occ, new BigDecimal("20.50")));

        assertFalse(s.withinBudget(b, ideas));
    }

    @Test
    void withinBudget_requiresNonNullBudget() {
        BudgetService s = new BudgetService();
        assertThrows(NullPointerException.class, () -> s.withinBudget(null, List.of()));
    }

    @Test
    void withinBudget_requiresNonNullIdeas() {
        BudgetService s = new BudgetService();
        Budget b = newBudget(new BigDecimal("10.00"));
        assertThrows(NullPointerException.class, () -> s.withinBudget(b, null));
    }

    // -------------------------
    // Tests: totalEstimatedCostForOccasion
    // -------------------------

    @Test
    void totalEstimatedCostForOccasion_throwsWhenCreatedWithoutRepo() {
        BudgetService s = new BudgetService();
        assertThrows(IllegalStateException.class, () -> s.totalEstimatedCostForOccasion(UUID.randomUUID()));
    }

    @Test
    void totalEstimatedCostForOccasion_requiresNonNullOccasionId_whenRepoPresent() {
        GiftIdeaRepositoryPort repo = mock(GiftIdeaRepositoryPort.class);
        BudgetService s = new BudgetService(repo);

        assertThrows(NullPointerException.class, () -> s.totalEstimatedCostForOccasion(null));
    }

    @Test
    void totalEstimatedCostForOccasion_sumsCosts_andReturnsMoney() {
        GiftIdeaRepositoryPort repo = mock(GiftIdeaRepositoryPort.class);
        BudgetService s = new BudgetService(repo);

        UUID occasionId = UUID.randomUUID();
        when(repo.findByOccasionId(occasionId)).thenReturn(List.of(
                idea(occasionId, new BigDecimal("10.00")),
                idea(occasionId, new BigDecimal("20.50")),
                idea(occasionId, new BigDecimal("0.00"))));

        Money total = s.totalEstimatedCostForOccasion(occasionId);

        assertNotNull(total);
        assertEquals(new BigDecimal("30.50"), total.amount());

        verify(repo, times(1)).findByOccasionId(occasionId);
        verifyNoMoreInteractions(repo);
    }

    @Test
    void totalEstimatedCostForOccasion_whenRepoReturnsEmpty_returnsZeroMoney() {
        GiftIdeaRepositoryPort repo = mock(GiftIdeaRepositoryPort.class);
        BudgetService s = new BudgetService(repo);

        UUID occasionId = UUID.randomUUID();
        when(repo.findByOccasionId(occasionId)).thenReturn(List.of());

        Money total = s.totalEstimatedCostForOccasion(occasionId);
        assertEquals(new BigDecimal("0.00"), total.amount());
    }
}
