package com.example.approval.infrastructure;

import com.example.approval.application.port.ClockPort;

import java.time.Instant;

/** Production adapter for the time port. */
public final class SystemClockAdapter implements ClockPort {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
