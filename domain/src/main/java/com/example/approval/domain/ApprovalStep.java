package com.example.approval.domain;

import java.util.Objects;

/**
 * One desk the request must pass: e.g. "Manager", then "Finance".
 * Status changes are package-private so only the aggregate
 * (ApprovalRequest) can move a step, after checking every rule.
 */
public final class ApprovalStep {
    private final String name;
    private final EmployeeId approver;
    private StepStatus status = StepStatus.PENDING;

    public ApprovalStep(String name, EmployeeId approver) {
        this.name = Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Step name cannot be blank");
        }
        this.approver = Objects.requireNonNull(approver, "approver");
    }

    void approve() {
        status = StepStatus.APPROVED;
    }

    void reject() {
        status = StepStatus.REJECTED;
    }

    public String name() {
        return name;
    }

    public EmployeeId approver() {
        return approver;
    }

    public StepStatus status() {
        return status;
    }
}
