package com.acme.app.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    /** 소유자/관리자 전용 — 액션 종류·수행자·기간으로 필터, 최근순 페이징 */
    @GetMapping
    public ResponseEntity<Page<AuditLog>> list(
            @PathVariable UUID workspaceId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) UUID actorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(auditLogService.search(
                workspaceId, action, actorId, from, to, PageRequest.of(page, 50)));
    }

    /** CSV 다운로드 — 컴플라이언스 제출용 */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv(@PathVariable UUID workspaceId) {
        byte[] csv = auditLogService.exportCsv(workspaceId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=audit-logs.csv")
                .body(csv);
    }
}
