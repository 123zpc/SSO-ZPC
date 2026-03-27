package com.zpc.sso.server.service;

import com.zpc.sso.server.domain.AuditLogRecord;
import com.zpc.sso.server.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String eventType, String principal, String clientId, String sourceIp, String detail) {
        AuditLogRecord record = new AuditLogRecord();
        record.setEventType(eventType);
        record.setPrincipal(principal);
        record.setClientId(clientId);
        record.setSourceIp(sourceIp);
        record.setDetail(detail);
        auditLogRepository.save(record);
    }
}
