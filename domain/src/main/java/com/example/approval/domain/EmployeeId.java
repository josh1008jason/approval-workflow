package com.example.approval.domain;

import java.util.Objects;

/** Value object: an employee identifier that can never be blank. */
public record EmployeeId(String value) {
    public EmployeeId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("EmployeeId cannot be blank");
        }
    }
}
