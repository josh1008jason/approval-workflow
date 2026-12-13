package com.example.approval.domain;

import com.example.approval.domain.event.ApprovalSubmitted;
import com.example.approval.domain.event.RequestApproved;
import com.example.approval.domain.event.StepApproved;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApprovalRequestTest {

    private final EmployeeId joshua = new EmployeeId("joshua");
    private final EmployeeId manager = new EmployeeId("manager");
    private final EmployeeId finance = new EmployeeId("finance");
    private final Instant now = Instant.parse("2026-12-13T10:00:00Z");

    private ApprovalRequest newRequest() {
        return ApprovalRequest.submit(
                new ApprovalRequestId("req-1"), joshua, "New laptop",
                new Money(new BigDecimal("50000"), Currency.getInstance("INR")),
                List.of(new ApprovalStep("Manager", manager),
                        new ApprovalStep("Finance", finance)),
                now, now.plus(3, ChronoUnit.DAYS));
    }

    // ---------- Legal transitions ----------

    @Test
    void fullApprovalFlow() {
        ApprovalRequest request = newRequest();
        request.approve(manager, now);
        assertEquals(RequestStatus.IN_REVIEW, request.status());
        assertEquals("Finance", request.currentStep().orElseThrow().name());

        request.approve(finance, now);
        assertEquals(RequestStatus.APPROVED, request.status());
        assertTrue(request.currentStep().isEmpty());
    }

    @Test
    void rejectionEndsTheWorkflow() {
        ApprovalRequest request = newRequest();
        request.reject(manager, now);
        assertEquals(RequestStatus.REJECTED, request.status());
    }

    @Test
    void requesterCanCancel() {
        ApprovalRequest request = newRequest();
        request.cancel(joshua, now);
        assertEquals(RequestStatus.CANCELLED, request.status());
    }

    @Test
    void eventsAreRecordedInOrder() {
        ApprovalRequest request = newRequest();
        request.approve(manager, now);
        request.approve(finance, now);

        var events = request.pullEvents();
        assertEquals(4, events.size());
        assertTrue(events.get(0) instanceof ApprovalSubmitted);
        assertTrue(events.get(1) instanceof StepApproved);
        assertTrue(events.get(2) instanceof StepApproved);
        assertTrue(events.get(3) instanceof RequestApproved);
        assertTrue(request.pullEvents().isEmpty(), "diary is cleared after pulling");
    }

    // ---------- Illegal transitions ----------

    @Test
    void financeCannotApproveBeforeManager() {
        ApprovalRequest request = newRequest();
        assertThrows(IllegalStateException.class, () -> request.approve(finance, now));
        assertEquals(RequestStatus.IN_REVIEW, request.status());
    }

    @Test
    void requesterCannotApproveOwnRequest() {
        assertThrows(IllegalArgumentException.class, () ->
                ApprovalRequest.submit(new ApprovalRequestId("req-2"), joshua, "Laptop",
                        new Money(new BigDecimal("1000"), Currency.getInstance("INR")),
                        List.of(new ApprovalStep("Manager", joshua)),
                        now, now.plus(1, ChronoUnit.DAYS)));
    }

    @Test
    void cannotApproveAfterRejection() {
        ApprovalRequest request = newRequest();
        request.reject(manager, now);
        assertThrows(IllegalStateException.class, () -> request.approve(finance, now));
    }

    @Test
    void cannotApproveAfterFinalApproval() {
        ApprovalRequest request = newRequest();
        request.approve(manager, now);
        request.approve(finance, now);
        assertThrows(IllegalStateException.class, () -> request.approve(finance, now));
    }

    @Test
    void cannotApproveAfterDeadline() {
        ApprovalRequest request = newRequest();
        Instant tooLate = now.plus(4, ChronoUnit.DAYS);
        assertThrows(IllegalStateException.class, () -> request.approve(manager, tooLate));
        assertEquals(RequestStatus.EXPIRED, request.status());
    }

    @Test
    void onlyRequesterCanCancel() {
        ApprovalRequest request = newRequest();
        assertThrows(IllegalStateException.class, () -> request.cancel(manager, now));
        assertEquals(RequestStatus.IN_REVIEW, request.status());
    }

    @Test
    void cannotCancelAfterApproval() {
        ApprovalRequest request = newRequest();
        request.approve(manager, now);
        request.approve(finance, now);
        assertThrows(IllegalStateException.class, () -> request.cancel(joshua, now));
    }

    @Test
    void submitRequiresAtLeastOneStep() {
        assertThrows(IllegalArgumentException.class, () ->
                ApprovalRequest.submit(new ApprovalRequestId("req-3"), joshua, "Laptop",
                        new Money(new BigDecimal("1000"), Currency.getInstance("INR")),
                        List.of(), now, now.plus(1, ChronoUnit.DAYS)));
    }

    @Test
    void moneyMustBePositive() {
        assertThrows(IllegalArgumentException.class, () ->
                new Money(BigDecimal.ZERO, Currency.getInstance("INR")));
    }
}
