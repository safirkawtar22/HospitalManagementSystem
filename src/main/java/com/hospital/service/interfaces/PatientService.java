package com.hospital.service.interfaces;

import com.hospital.entity.Patient;

import java.util.List;

public interface PatientService {
    List<Patient> findAll();
    Patient findById(Long id);
    Patient save(Patient value);
    void delete(Long id);
    void changerStatut(Long id);
}
