package com.example.approval.domain.event;

import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.EmployeeId;

import java.time.Instant;

public record RequestCancelled(ApprovalRequestId requestId, EmployeeId cancelledBy, Instant occurredAt)
        implements DomainEvent {
}
