package com.minibank.infrastructure.audit;

import com.minibank.domain.audit.AuditLog;
import com.minibank.domain.audit.AuditLogRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuditLogRepositoryAdapter implements AuditLogRepository {

    private final AuditLogJpaRepository jpa;

    public AuditLogRepositoryAdapter(AuditLogJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public AuditLog save(AuditLog entry) {
        return jpa.save(AuditLogEntity.fromDomain(entry)).toDomain();
    }

    @Override
    public List<AuditLog> findByCorrelationId(String correlationId) {
        return jpa.findByCorrelationId(correlationId).stream()
            .map(AuditLogEntity::toDomain)
            .toList();
    }
}
