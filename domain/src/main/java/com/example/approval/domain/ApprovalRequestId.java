package com.example.approval.domain;

import java.util.Objects;

/** Value object: an approval request identifier that can never be blank. */
public record ApprovalRequestId(String value) {
    public ApprovalRequestId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("ApprovalRequestId cannot be blank");
        }
    }
}
