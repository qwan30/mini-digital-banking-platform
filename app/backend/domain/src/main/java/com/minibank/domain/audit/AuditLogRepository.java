package com.minibank.domain.audit;

import java.util.List;

public interface AuditLogRepository {

    AuditLog save(AuditLog entry);

    List<AuditLog> findByCorrelationId(String correlationId);
}
