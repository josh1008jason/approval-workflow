package com.example.approval.domain.event;

import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.EmployeeId;

import java.time.Instant;

public record StepApproved(ApprovalRequestId requestId, String stepName,
                           EmployeeId approver, Instant occurredAt)
        implements DomainEvent {
}
