package com.hospital.service.interfaces;
import com.hospital.entity.DossierPatient; import java.util.List;
public interface DossierPatientService { List<DossierPatient> findAll(); DossierPatient findById(Long id); DossierPatient save(DossierPatient value); void delete(Long id); }
