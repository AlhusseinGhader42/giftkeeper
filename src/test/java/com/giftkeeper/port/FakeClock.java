package com.giftkeeper.port;

import java.time.LocalDate;

public final class FakeClock implements Clock {
    private LocalDate today;

    public FakeClock(LocalDate today) {
        this.today = today;
    }

    public void setToday(LocalDate today) {
        this.today = today;
    }

    @Override
    public LocalDate today() {
        return today;
    }
}