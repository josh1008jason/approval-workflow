package com.example.approval.domain.event;

import com.example.approval.domain.ApprovalRequestId;

import java.time.Instant;

/** Something that already happened. Commands ask; events state facts. */
public sealed interface DomainEvent
        permits ApprovalSubmitted, StepApproved, RequestApproved,
                RequestRejected, RequestCancelled, RequestExpired {
    ApprovalRequestId requestId();
    Instant occurredAt();
}
