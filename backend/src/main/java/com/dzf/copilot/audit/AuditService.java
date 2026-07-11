package com.dzf.copilot.audit;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AuditService {
    private final List<AuditEvent> events = new ArrayList<>();

    public synchronized AuditEvent record(String tenantId, String userId, String traceId, String eventType, String summary) {
        AuditEvent event = new AuditEvent(UUID.randomUUID().toString(), tenantId, userId, traceId, eventType, summary, Instant.now());
        events.add(event);
        return event;
    }

    public synchronized List<AuditEvent> findByTraceId(String traceId) {
        return events.stream().filter(event -> event.traceId().equals(traceId)).toList();
    }

    public record AuditEvent(String id, String tenantId, String userId, String traceId,
                             String eventType, String summary, Instant createdAt) { }
}
