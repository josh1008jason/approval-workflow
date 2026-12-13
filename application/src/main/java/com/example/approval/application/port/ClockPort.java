package com.example.approval.application.port;

import java.time.Instant;

/** Outbound port: time. Tests plug in a fixed clock; production uses the system clock. */
public interface ClockPort {
    Instant now();
}
