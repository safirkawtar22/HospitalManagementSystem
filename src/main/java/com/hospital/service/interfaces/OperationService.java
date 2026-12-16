package com.hospital.service.interfaces;
import com.hospital.entity.Operation; import java.util.List;
public interface OperationService { List<Operation> findAll(); Operation findById(Long id); Operation save(Operation value); void delete(Long id); }
