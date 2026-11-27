package com.digitalcertificate.repository;

import com.digitalcertificate.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.time.LocalDateTime;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long>, JpaSpecificationExecutor<Certificate> {
    Optional<Certificate> findByCertificateId(String certificateId);

    boolean existsByIssuerId(Long issuerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Certificate c where c.certificateId = :certificateId")
    Optional<Certificate> findByCertificateIdForUpdate(@Param("certificateId") String certificateId);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime from, LocalDateTime to);

    @Query("select coalesce(sum(c.verificationCount), 0) from Certificate c where c.issuer.id = :issuerId")
    long sumVerificationsByIssuer(@Param("issuerId") Long issuerId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Certificate c set c.verificationCount = c.verificationCount + 1 where c.certificateId = :certificateId")
    int incrementVerificationCount(@Param("certificateId") String certificateId);
}
