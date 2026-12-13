package com.example.approval.application.command;

import com.example.approval.domain.ApprovalRequestId;

public record ExpireApprovalRequestCommand(ApprovalRequestId id) {
}
