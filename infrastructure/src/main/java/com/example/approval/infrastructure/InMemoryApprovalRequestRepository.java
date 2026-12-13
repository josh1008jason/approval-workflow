package com.example.approval.infrastructure;

import com.example.approval.application.port.ApprovalRequestRepository;
import com.example.approval.domain.ApprovalRequest;
import com.example.approval.domain.ApprovalRequestId;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Test/demo adapter for the persistence port. Swap for JPA later; domain unchanged. */
public final class InMemoryApprovalRequestRepository implements ApprovalRequestRepository {
    private final Map<ApprovalRequestId, ApprovalRequest> store = new HashMap<>();

    @Override
    public void save(ApprovalRequest request) {
        store.put(request.id(), request);
    }

    @Override
    public Optional<ApprovalRequest> findById(ApprovalRequestId id) {
        return Optional.ofNullable(store.get(id));
    }
}
