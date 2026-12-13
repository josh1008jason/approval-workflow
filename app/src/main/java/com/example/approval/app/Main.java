package com.example.approval.app;

import com.example.approval.application.ApprovalWorkflowService;
import com.example.approval.application.command.ApproveStepCommand;
import com.example.approval.application.command.SubmitApprovalRequestCommand;
import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.ApprovalStep;
import com.example.approval.domain.EmployeeId;
import com.example.approval.domain.Money;
import com.example.approval.infrastructure.ConsoleNotificationAdapter;
import com.example.approval.infrastructure.InMemoryApprovalRequestRepository;
import com.example.approval.infrastructure.SystemClockAdapter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.List;

/** Composition root: wires ports to adapters. A framework would do this in production. */
public final class Main {
    public static void main(String[] args) {
        var repository = new InMemoryApprovalRequestRepository();
        var service = new ApprovalWorkflowService(
                repository, new ConsoleNotificationAdapter(), new SystemClockAdapter());

        var id = new ApprovalRequestId("req-1");
        var joshua = new EmployeeId("joshua");
        var manager = new EmployeeId("manager");
        var finance = new EmployeeId("finance");

        service.handle(new SubmitApprovalRequestCommand(
                id, joshua, "New laptop",
                new Money(new BigDecimal("50000"), Currency.getInstance("INR")),
                List.of(new ApprovalStep("Manager", manager),
                        new ApprovalStep("Finance", finance)),
                Instant.now().plus(3, ChronoUnit.DAYS)));

        service.handle(new ApproveStepCommand(id, manager));
        service.handle(new ApproveStepCommand(id, finance));

        repository.findById(id).ifPresent(request ->
                System.out.println("Final status: " + request.status()));
    }
}
