package com.example.certificate.repository;

import com.example.certificate.entity.CertificateRequest;
import com.example.certificate.entity.RequestStatus;
import com.example.certificate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRequestRepository extends JpaRepository<CertificateRequest, Long> {

    List<CertificateRequest> findByExporter(User exporter);

    List<CertificateRequest> findByStatus(RequestStatus status);

    Optional<CertificateRequest> findByIdAndExporter(Long id, User exporter);
}
