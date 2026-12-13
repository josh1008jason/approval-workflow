package com.example.approval.domain;

import com.example.approval.domain.event.ApprovalSubmitted;
import com.example.approval.domain.event.DomainEvent;
import com.example.approval.domain.event.RequestApproved;
import com.example.approval.domain.event.RequestCancelled;
import com.example.approval.domain.event.RequestExpired;
import com.example.approval.domain.event.RequestRejected;
import com.example.approval.domain.event.StepApproved;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Aggregate root. All approval rules live here, in pure Java 17:
 * no Spring, no JPA, no database, no system clock (time is passed in).
 *
 * Legal transitions:
 *   IN_REVIEW --approve (current step approver)--> IN_REVIEW (next step) or APPROVED
 *   IN_REVIEW --reject  (current step approver)--> REJECTED
 *   IN_REVIEW --cancel  (requester only)---------> CANCELLED
 *   IN_REVIEW --deadline passes------------------> EXPIRED
 * Everything else throws and changes nothing.
 */
public final class ApprovalRequest {
    private final ApprovalRequestId id;
    private final EmployeeId requester;
    private final String title;
    private final Money amount;
    private final List<ApprovalStep> steps;
    private final Instant submittedAt;
    private final Instant deadline;
    private final List<DomainEvent> events = new ArrayList<>();
    private RequestStatus status;
    private int currentStepIndex = 0;

    private ApprovalRequest(ApprovalRequestId id, EmployeeId requester, String title,
                            Money amount, List<ApprovalStep> steps,
                            Instant submittedAt, Instant deadline) {
        this.id = id;
        this.requester = requester;
        this.title = title;
        this.amount = amount;
        this.steps = new ArrayList<>(steps);
        this.submittedAt = submittedAt;
        this.deadline = deadline;
        this.status = RequestStatus.IN_REVIEW;
    }

    public static ApprovalRequest submit(ApprovalRequestId id, EmployeeId requester,
                                         String title, Money amount,
                                         List<ApprovalStep> steps,
                                         Instant now, Instant deadline) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(requester, "requester");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(deadline, "deadline");
        if (title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        if (steps == null || steps.isEmpty()) {
            throw new IllegalArgumentException("At least one approval step is required");
        }
        if (!deadline.isAfter(now)) {
            throw new IllegalArgumentException("Deadline must be in the future");
        }
        for (ApprovalStep step : steps) {
            Objects.requireNonNull(step, "step");
            if (step.approver().equals(requester)) {
                throw new IllegalArgumentException(
                        "Requester cannot approve their own request");
            }
        }
        ApprovalRequest request =
                new ApprovalRequest(id, requester, title, amount, steps, now, deadline);
        request.events.add(new ApprovalSubmitted(id, now));
        return request;
    }

    public void approve(EmployeeId approver, Instant now) {
        requireInReview();
        requireBeforeDeadline(now);
        ApprovalStep step = steps.get(currentStepIndex);
        requireCurrentApprover(step, approver);
        step.approve();
        events.add(new StepApproved(id, step.name(), approver, now));
        currentStepIndex++;
        if (currentStepIndex == steps.size()) {
            status = RequestStatus.APPROVED;
            events.add(new RequestApproved(id, now));
        }
    }

    public void reject(EmployeeId approver, Instant now) {
        requireInReview();
        requireBeforeDeadline(now);
        ApprovalStep step = steps.get(currentStepIndex);
        requireCurrentApprover(step, approver);
        step.reject();
        status = RequestStatus.REJECTED;
        events.add(new RequestRejected(id, approver, now));
    }

    public void cancel(EmployeeId requestedBy, Instant now) {
        requireInReview();
        if (!requester.equals(requestedBy)) {
            throw new IllegalStateException("Only the requester can cancel this request");
        }
        status = RequestStatus.CANCELLED;
        events.add(new RequestCancelled(id, requestedBy, now));
    }

    /** Expires the request if the deadline has passed. Returns true if it expired. */
    public boolean expireIfPastDeadline(Instant now) {
        if (status == RequestStatus.IN_REVIEW && now.isAfter(deadline)) {
            status = RequestStatus.EXPIRED;
            events.add(new RequestExpired(id, now));
            return true;
        }
        return false;
    }

    private void requireInReview() {
        if (status != RequestStatus.IN_REVIEW) {
            throw new IllegalStateException(
                    "Request is " + status + " and can no longer change");
        }
    }

    private void requireBeforeDeadline(Instant now) {
        Objects.requireNonNull(now, "now");
        if (now.isAfter(deadline)) {
            status = RequestStatus.EXPIRED;
            events.add(new RequestExpired(id, now));
            throw new IllegalStateException("Request expired at " + deadline);
        }
    }

    private void requireCurrentApprover(ApprovalStep step, EmployeeId approver) {
        Objects.requireNonNull(approver, "approver");
        if (!step.approver().equals(approver)) {
            throw new IllegalStateException("Step '" + step.name()
                    + "' must be decided by " + step.approver().value()
                    + ", not " + approver.value());
        }
    }

    /** Returns events recorded since the last pull, then clears the diary. */
    public List<DomainEvent> pullEvents() {
        List<DomainEvent> copy = List.copyOf(events);
        events.clear();
        return copy;
    }

    public ApprovalRequestId id() { return id; }
    public EmployeeId requester() { return requester; }
    public String title() { return title; }
    public Money amount() { return amount; }
    public List<ApprovalStep> steps() { return Collections.unmodifiableList(steps); }
    public Instant submittedAt() { return submittedAt; }
    public Instant deadline() { return deadline; }
    public RequestStatus status() { return status; }

    public Optional<ApprovalStep> currentStep() {
        return status == RequestStatus.IN_REVIEW
                ? Optional.of(steps.get(currentStepIndex))
                : Optional.empty();
    }
}
