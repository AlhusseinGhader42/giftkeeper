package com.giftkeeper.port;

import java.time.Instant;

public interface ClockPort {
    Instant now();
}
