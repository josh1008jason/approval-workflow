package com.example.approval.application;

import com.example.approval.application.command.ApproveStepCommand;
import com.example.approval.application.command.CancelApprovalRequestCommand;
import com.example.approval.application.command.ExpireApprovalRequestCommand;
import com.example.approval.application.command.RejectStepCommand;
import com.example.approval.application.command.SubmitApprovalRequestCommand;
import com.example.approval.application.port.ApprovalRequestRepository;
import com.example.approval.application.port.ClockPort;
import com.example.approval.application.port.NotificationPort;
import com.example.approval.domain.ApprovalRequest;
import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.event.DomainEvent;

import java.util.Objects;

/**
 * Application service: the office clerk. It coordinates commands, ports and
 * events, but contains no business rules -- those live in the domain.
 */
public final class ApprovalWorkflowService {
    private final ApprovalRequestRepository repository;
    private final NotificationPort notifications;
    private final ClockPort clock;

    public ApprovalWorkflowService(ApprovalRequestRepository repository,
                                   NotificationPort notifications,
                                   ClockPort clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.notifications = Objects.requireNonNull(notifications, "notifications");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void handle(SubmitApprovalRequestCommand command) {
        ApprovalRequest request = ApprovalRequest.submit(
                command.id(), command.requester(), command.title(), command.amount(),
                command.steps(), clock.now(), command.deadline());
        repository.save(request);
        publish(request);
    }

    public void handle(ApproveStepCommand command) {
        ApprovalRequest request = load(command.id());
        request.approve(command.approver(), clock.now());
        repository.save(request);
        publish(request);
    }

    public void handle(RejectStepCommand command) {
        ApprovalRequest request = load(command.id());
        request.reject(command.approver(), clock.now());
        repository.save(request);
        publish(request);
    }

    public void handle(CancelApprovalRequestCommand command) {
        ApprovalRequest request = load(command.id());
        request.cancel(command.requestedBy(), clock.now());
        repository.save(request);
        publish(request);
    }

    public void handle(ExpireApprovalRequestCommand command) {
        ApprovalRequest request = load(command.id());
        if (request.expireIfPastDeadline(clock.now())) {
            repository.save(request);
            publish(request);
        }
    }

    private ApprovalRequest load(ApprovalRequestId id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No approval request " + id.value()));
    }

    private void publish(ApprovalRequest request) {
        for (DomainEvent event : request.pullEvents()) {
            notifications.notify(event.getClass().getSimpleName()
                    + " for request " + event.requestId().value()
                    + " at " + event.occurredAt());
        }
    }
}
