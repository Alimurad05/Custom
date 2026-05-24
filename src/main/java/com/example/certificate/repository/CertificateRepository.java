package com.example.certificate.repository;

import com.example.certificate.entity.Certificate;
import com.example.certificate.entity.CertificateRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByCertificateNumber(String certificateNumber);

    Optional<Certificate> findByVerificationCode(String verificationCode);

    Optional<Certificate> findByRequest(CertificateRequest request);

    @Query("SELECT c FROM Certificate c " +
           "JOIN FETCH c.request r " +
           "JOIN FETCH r.product " +
           "JOIN FETCH r.exporter " +
           "JOIN FETCH c.issuedBy " +
           "WHERE c.certificateNumber = :number")
    Optional<Certificate> findByCertificateNumberWithDetails(@Param("number") String number);

    @Query("SELECT c FROM Certificate c " +
           "JOIN FETCH c.request r " +
           "JOIN FETCH r.product " +
           "JOIN FETCH r.exporter " +
           "JOIN FETCH c.issuedBy " +
           "ORDER BY c.issuedAt DESC")
    List<Certificate> findAllWithDetails();

    @Query("SELECT c FROM Certificate c " +
           "JOIN FETCH c.request r " +
           "JOIN FETCH r.product " +
           "JOIN FETCH r.exporter " +
           "JOIN FETCH c.issuedBy " +
           "WHERE c.id = :id")
    Optional<Certificate> findByIdWithDetails(@Param("id") Long id);
}
