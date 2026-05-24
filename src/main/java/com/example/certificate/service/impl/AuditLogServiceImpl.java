package com.example.certificate.service.impl;

import com.example.certificate.entity.AuditLog;
import com.example.certificate.entity.CertificateRequest;
import com.example.certificate.entity.User;
import com.example.certificate.repository.AuditLogRepository;
import com.example.certificate.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public void log(User performedBy, String action, CertificateRequest request, String notes) {
        AuditLog entry = AuditLog.builder()
                .performedBy(performedBy)
                .action(action)
                .request(request)
                .performedAt(LocalDateTime.now())
                .notes(notes)
                .build();
        auditLogRepository.save(entry);
    }
}
