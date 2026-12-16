package com.hospital.repository;
import com.hospital.entity.OperationInfirmier;
import com.hospital.entity.OperationInfirmierId;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OperationInfirmierRepository extends JpaRepository<OperationInfirmier, OperationInfirmierId> {}
