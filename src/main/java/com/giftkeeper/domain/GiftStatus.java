package com.giftkeeper.domain;

public enum GiftStatus {
    IDEA,
    SHORTLISTED,
    PURCHASED,
    GIVEN,
    DISCARDED;

    public boolean canTransitionTo(GiftStatus next) {
        if (next == null)
            return false;
        if (this == next)
            return true;

        return switch (this) {
            case IDEA -> (next == SHORTLISTED || next == PURCHASED || next == DISCARDED);

            case SHORTLISTED -> (next == IDEA || next == PURCHASED || next == GIVEN || next == DISCARDED);

            case PURCHASED -> (next == GIVEN || next == DISCARDED);

            case GIVEN, DISCARDED -> false;
        };
    }

    public boolean isTerminal() {
        return this == GIVEN || this == DISCARDED;
    }
}
