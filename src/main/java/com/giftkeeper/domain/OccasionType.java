package com.giftkeeper.domain;

public enum OccasionType {

    BIRTHDAY(true),
    WEDDING(false),
    ANNIVERSARY(true),
    GRADUATION(false),
    OTHER(false);

    private final boolean recurringYearly;

    OccasionType(boolean recurringYearly) {
        this.recurringYearly = recurringYearly;
    }

    public boolean isRecurringYearly() {
        return recurringYearly;
    }
}
