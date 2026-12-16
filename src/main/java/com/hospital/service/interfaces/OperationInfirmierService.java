package com.hospital.service.interfaces;
import com.hospital.entity.OperationInfirmier; import com.hospital.entity.OperationInfirmierId; import java.util.List;
public interface OperationInfirmierService { List<OperationInfirmier> findAll(); OperationInfirmier findById(OperationInfirmierId id); OperationInfirmier save(OperationInfirmier value); void delete(OperationInfirmierId id); }
