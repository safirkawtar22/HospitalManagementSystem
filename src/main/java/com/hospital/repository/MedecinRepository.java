package com.hospital.repository;
import com.hospital.entity.Medecin;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MedecinRepository extends JpaRepository<Medecin, Long> {}
