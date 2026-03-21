package com.backoffice.core.controller;

import com.backoffice.core.domain.AuditLog;
import com.backoffice.core.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/audit")
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    public AuditController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    public String listAuditLogs(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<AuditLog> logsPage = auditLogRepository.findAll(PageRequest.of(page, 15, Sort.by(Sort.Direction.DESC, "timestamp")));
        model.addAttribute("logsPage", logsPage);
        return "audit-list";
    }
}
