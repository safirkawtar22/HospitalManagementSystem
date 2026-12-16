package com.hospital.service.interfaces;

import com.hospital.dto.SalleForm;
import com.hospital.entity.Salle;

import java.util.List;

public interface SalleService {
    List<Salle> findAll();
    Salle findById(Long id);
    Salle save(Salle value);
    void delete(Long id);
    Salle enregistrer(SalleForm form);
    void changerStatut(Long id);
}
