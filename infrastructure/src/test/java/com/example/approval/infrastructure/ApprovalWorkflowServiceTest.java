package com.example.approval.infrastructure;

import com.example.approval.application.ApprovalWorkflowService;
import com.example.approval.application.command.ApproveStepCommand;
import com.example.approval.application.command.ExpireApprovalRequestCommand;
import com.example.approval.application.command.SubmitApprovalRequestCommand;
import com.example.approval.domain.ApprovalRequestId;
import com.example.approval.domain.ApprovalStep;
import com.example.approval.domain.EmployeeId;
import com.example.approval.domain.Money;
import com.example.approval.domain.RequestStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration test through the ports, using the in-memory test adapters. */
class ApprovalWorkflowServiceTest {

    private final Instant now = Instant.parse("2026-12-13T10:00:00Z");
    private final ApprovalRequestId id = new ApprovalRequestId("req-1");
    private final EmployeeId joshua = new EmployeeId("joshua");
    private final EmployeeId manager = new EmployeeId("manager");
    private final EmployeeId finance = new EmployeeId("finance");

    private final InMemoryApprovalRequestRepository repository =
            new InMemoryApprovalRequestRepository();
    private final RecordingNotificationAdapter notifications =
            new RecordingNotificationAdapter();
    private final FixedClockAdapter clock = new FixedClockAdapter(now);
    private final ApprovalWorkflowService service =
            new ApprovalWorkflowService(repository, notifications, clock);

    private void submit() {
        service.handle(new SubmitApprovalRequestCommand(
                id, joshua, "New laptop",
                new Money(new BigDecimal("50000"), Currency.getInstance("INR")),
                List.of(new ApprovalStep("Manager", manager),
                        new ApprovalStep("Finance", finance)),
                now.plus(3, ChronoUnit.DAYS)));
    }

    @Test
    void fullFlowPublishesNotifications() {
        submit();
        service.handle(new ApproveStepCommand(id, manager));
        service.handle(new ApproveStepCommand(id, finance));

        assertEquals(RequestStatus.APPROVED,
                repository.findById(id).orElseThrow().status());
        assertTrue(notifications.messages().stream()
                .anyMatch(m -> m.contains("ApprovalSubmitted")));
        assertTrue(notifications.messages().stream()
                .anyMatch(m -> m.contains("RequestApproved")));
    }

    @Test
    void wrongApproverIsRejectedByTheDomain() {
        submit();
        assertThrows(IllegalStateException.class,
                () -> service.handle(new ApproveStepCommand(id, finance)));
    }

    @Test
    void requestExpiresWhenClockPassesDeadline() {
        submit();
        clock.set(now.plus(4, ChronoUnit.DAYS));
        service.handle(new ExpireApprovalRequestCommand(id));

        assertEquals(RequestStatus.EXPIRED,
                repository.findById(id).orElseThrow().status());
        assertTrue(notifications.messages().stream()
                .anyMatch(m -> m.contains("RequestExpired")));
    }

    @Test
    void unknownRequestFails() {
        assertThrows(IllegalArgumentException.class, () ->
                service.handle(new ApproveStepCommand(
                        new ApprovalRequestId("missing"), manager)));
    }
}
