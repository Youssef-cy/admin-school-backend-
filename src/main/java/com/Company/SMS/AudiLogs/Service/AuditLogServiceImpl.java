package com.Company.SMS.AudiLogs.Service;

import com.Company.SMS.Repository.AuditLogRepo;
import com.Company.SMS.Entities.AuditLog;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl {

    private final AuditLogRepo auditLogRepo;


    public Page<AuditLog> getAllLogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditLogRepo.findAll(pageable);
    }

    public Page<AuditLog> getAllLogs(int page, int size, String action) {
        Pageable pageable = PageRequest.of(page, size);
        if (action != null && !action.isBlank()) {
            return auditLogRepo.findByActionOrderByChangedAtDesc(action, pageable);
        }
        return auditLogRepo.findAll(pageable);
    }

    public Page<AuditLog> getRecordHistory(String tableName, Long recordId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditLogRepo.findByTableNameAndRecordIdOrderByChangedAtDesc(tableName, recordId, pageable);
    }

    public AuditLog createLog(AuditLog auditLog) {
        if (auditLog.getChangedAt() == null) {
            auditLog.setChangedAt(java.time.LocalDateTime.now());
        }
        return auditLogRepo.save(auditLog);
    }
}
