package com.backoffice.core.service;

import com.backoffice.core.domain.AuditLog;
import com.backoffice.core.repository.AuditLogRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAction(String actionType, String targetUsername, String details) {
        String performedBy = "SYSTEM";
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            performedBy = auth.getName();
        }

        AuditLog log = new AuditLog(actionType, targetUsername, performedBy, details, LocalDateTime.now());
        auditLogRepository.save(log);
    }
}
