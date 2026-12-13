package com.example.approval.domain.event;

import com.example.approval.domain.ApprovalRequestId;

import java.time.Instant;

public record ApprovalSubmitted(ApprovalRequestId requestId, Instant occurredAt)
        implements DomainEvent {
}
