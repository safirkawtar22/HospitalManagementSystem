package com.hospital.repository;
import com.hospital.entity.DossierPatient;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DossierPatientRepository extends JpaRepository<DossierPatient, Long> {}
