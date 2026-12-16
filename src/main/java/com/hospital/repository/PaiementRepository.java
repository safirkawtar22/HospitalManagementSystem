package com.hospital.repository;

import com.hospital.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    boolean existsByConsultationId(Long consultationId);
    boolean existsByOperationId(Long operationId);
}
