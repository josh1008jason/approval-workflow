package com.example.approval.infrastructure;

import com.example.approval.application.port.ClockPort;

import java.time.Instant;
import java.util.Objects;

/** Test adapter for the time port: tests set the time instead of waiting. */
public final class FixedClockAdapter implements ClockPort {
    private Instant now;

    public FixedClockAdapter(Instant now) {
        this.now = Objects.requireNonNull(now, "now");
    }

    public void set(Instant now) {
        this.now = Objects.requireNonNull(now, "now");
    }

    @Override
    public Instant now() {
        return now;
    }
}
