package com.enterprise.audit.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_name", nullable = false, length = 120)
    private String entityName;

    @Column(name = "entity_id", nullable = false, length = 100)
    private String entityId;

    @Column(nullable = false, length = 30)
    private String action;

    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    protected AuditLog() { }

    public AuditLog(String entityName, String entityId, String action,
                    String performedBy, Instant occurredAt) {
        this.entityName = entityName;
        this.entityId = entityId;
        this.action = action;
        this.performedBy = performedBy;
        this.occurredAt = occurredAt;
    }

    public Long getId() { return id; }
    public String getEntityName() { return entityName; }
    public String getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getPerformedBy() { return performedBy; }
    public Instant getOccurredAt() { return occurredAt; }

    @Override
    public String toString() {
        return "AuditLog{id=" + id
                + ", entityName='" + entityName + '\''
                + ", entityId='" + entityId + '\''
                + ", action='" + action + '\''
                + ", performedBy='" + performedBy + '\''
                + ", occurredAt=" + occurredAt + '}';
    }
}
