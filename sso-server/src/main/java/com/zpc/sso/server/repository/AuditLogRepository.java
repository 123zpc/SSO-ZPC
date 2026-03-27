package com.zpc.sso.server.repository;

import com.zpc.sso.server.domain.AuditLogRecord;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLogRecord, Long> {

    long countByEventTypeAndCreatedAtAfter(String eventType, Instant createdAt);

    List<AuditLogRecord> findTop12ByOrderByCreatedAtDesc();
}
