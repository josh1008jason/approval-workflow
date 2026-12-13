package com.example.approval.application.command;

import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.ApprovalStep;
import com.example.approval.domain.EmployeeId;
import com.example.approval.domain.Money;

import java.time.Instant;
import java.util.List;

/** Command: "please submit this request". Carries data, decides nothing. */
public record SubmitApprovalRequestCommand(
        ApprovalRequestId id,
        EmployeeId requester,
        String title,
        Money amount,
        List<ApprovalStep> steps,
        Instant deadline) {
}
