package com.Company.SMS.AudiLogs.Controller;

import com.Company.SMS.AudiLogs.Service.AuditLogServiceImpl;
import com.Company.SMS.Entities.AuditLog;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogServiceImpl auditLogService;

    // GET /api/v1/audit-logs?page=0&size=20&action=INSERT
    @GetMapping
    public ResponseEntity<Page<AuditLog>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String action) {
        return ResponseEntity.ok(auditLogService.getAllLogs(page, size, action));
    }

    // GET /api/v1/audit-logs/{tableName}/{recordId}?page=0&size=10
    @GetMapping("/{tableName}/{recordId}")
    public ResponseEntity<Page<AuditLog>> getRecordHistory(
            @PathVariable String tableName,
            @PathVariable Long recordId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(auditLogService.getRecordHistory(tableName, recordId, page, size));
    }

    // POST /api/v1/audit-logs
    @PostMapping
    public ResponseEntity<AuditLog> createLog(@RequestBody AuditLog auditLog) {
        return ResponseEntity.ok(auditLogService.createLog(auditLog));
    }
}
