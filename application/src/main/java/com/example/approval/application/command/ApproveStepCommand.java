package com.example.approval.application.command;

import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.EmployeeId;

public record ApproveStepCommand(ApprovalRequestId id, EmployeeId approver) {
}
