package com.example.certificate.service;

import com.example.certificate.entity.CertificateRequest;
import com.example.certificate.entity.User;

public interface AuditLogService {

    void log(User performedBy, String action, CertificateRequest request, String notes);
}
