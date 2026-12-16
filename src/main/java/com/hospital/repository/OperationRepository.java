package com.hospital.repository;
import com.hospital.entity.Operation;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OperationRepository extends JpaRepository<Operation, Long> {}
