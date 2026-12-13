package com.example.approval.domain.event;

import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.EmployeeId;

import java.time.Instant;

public record RequestRejected(ApprovalRequestId requestId, EmployeeId rejectedBy, Instant occurredAt)
        implements DomainEvent {
}
