package com.giftkeeper.domain;

import java.time.LocalDate;
import java.util.List;

public interface ReminderPolicy {
    List<LocalDate> reminderDatesFor(LocalDate occasionDate);
}
