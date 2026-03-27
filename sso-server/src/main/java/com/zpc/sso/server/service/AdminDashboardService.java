package com.zpc.sso.server.service;

import com.zpc.sso.server.domain.AuditLogRecord;
import com.zpc.sso.server.domain.SsoClient;
import com.zpc.sso.server.repository.AuditLogRepository;
import com.zpc.sso.server.repository.SsoClientRepository;
import com.zpc.sso.server.repository.SsoUserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {

    private final SsoUserRepository userRepository;
    private final SsoClientRepository clientRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminDashboardService(SsoUserRepository userRepository,
                                 SsoClientRepository clientRepository,
                                 AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse loadDashboard() {
        Instant startOfDay = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
        Metrics metrics = new Metrics(
                userRepository.countByEnabledTrue(),
                clientRepository.countByEnabledTrue(),
                auditLogRepository.countByEventTypeAndCreatedAtAfter("LOGIN_SUCCESS", startOfDay),
                auditLogRepository.countByEventTypeAndCreatedAtAfter("TOKEN_ISSUED", startOfDay));

        List<AuditEntry> recentActivity = auditLogRepository.findTop12ByOrderByCreatedAtDesc().stream()
                .map(this::toAuditEntry)
                .toList();
        List<ClientCard> clients = clientRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toClientCard)
                .toList();

        return new DashboardResponse(metrics, recentActivity, clients);
    }

    private AuditEntry toAuditEntry(AuditLogRecord record) {
        return new AuditEntry(
                record.getId(),
                record.getEventType(),
                record.getPrincipal(),
                record.getClientId(),
                record.getSourceIp(),
                record.getDetail(),
                record.getCreatedAt());
    }

    private ClientCard toClientCard(SsoClient client) {
        return new ClientCard(
                client.getClientId(),
                client.isEnabled(),
                client.getRedirectUris(),
                client.getScopes(),
                client.getGrantTypes(),
                client.getCreatedAt());
    }

    public record DashboardResponse(Metrics metrics, List<AuditEntry> recentActivity, List<ClientCard> clients) {
    }

    public record Metrics(long totalUsers, long totalClients, long loginsToday, long tokensIssuedToday) {
    }

    public record AuditEntry(Long id, String eventType, String principal, String clientId, String sourceIp,
                             String detail, Instant createdAt) {
    }

    public record ClientCard(String clientId, boolean enabled, java.util.Set<String> redirectUris,
                             java.util.Set<String> scopes, java.util.Set<String> grantTypes, Instant createdAt) {
    }
}
