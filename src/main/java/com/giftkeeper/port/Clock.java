package com.giftkeeper.port;

import java.time.LocalDate;

public interface Clock {
    LocalDate today();
}