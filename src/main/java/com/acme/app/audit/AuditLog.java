package com.acme.app.audit;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID workspaceId;

    @Column(nullable = false)
    private UUID actorId;

    @Column(nullable = false)
    private String action;      // e.g. MEMBER_INVITED, ROLE_CHANGED, SETTINGS_UPDATED, POST_DELETED

    @Column(columnDefinition = "jsonb")
    private String detail;      // before/after snapshot

    private String actorIp;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public static AuditLog of(UUID workspaceId, UUID actorId, String action, String detail, String actorIp) {
        AuditLog l = new AuditLog();
        l.workspaceId = workspaceId;
        l.actorId = actorId;
        l.action = action;
        l.detail = detail;
        l.actorIp = actorIp;
        return l;
    }
}
