package com.giftkeeper.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Budget(BigDecimal limit) {

    public Budget {
        Objects.requireNonNull(limit, "limit must not be null");
        if (limit.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("limit must be >= 0");
    }

    public static Budget of(BigDecimal limit) {
        return new Budget(limit);
    }
}
