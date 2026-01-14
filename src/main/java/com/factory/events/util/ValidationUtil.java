package com.factory.events.util;

import java.time.Duration;
import java.time.Instant;

public class ValidationUtil {

    public static final long MAX_DURATION_MS = 6L * 60L * 60L * 1000L; // 6 hours

    public static boolean isDurationValid(long durationMs) {
        return durationMs >= 0 && durationMs <= MAX_DURATION_MS;
    }

    public static boolean isEventTimeValid(Instant eventTime, Instant now) {
        Instant allowedFuture = now.plus(Duration.ofMinutes(15));
        return !eventTime.isAfter(allowedFuture);
    }
}
