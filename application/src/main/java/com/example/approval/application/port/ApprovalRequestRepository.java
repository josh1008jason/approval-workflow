package com.example.approval.application.port;

import com.example.approval.domain.ApprovalRequest;
import com.example.approval.domain.ApprovalRequestId;

import java.util.Optional;

/** Outbound port: persistence. Implemented by an adapter (in-memory, JPA, ...). */
public interface ApprovalRequestRepository {
    void save(ApprovalRequest request);
    Optional<ApprovalRequest> findById(ApprovalRequestId id);
}
