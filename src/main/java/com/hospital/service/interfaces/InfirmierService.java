package com.hospital.service.interfaces;

import com.hospital.dto.InfirmierForm;
import com.hospital.entity.Infirmier;

import java.util.List;

public interface InfirmierService {
    List<Infirmier> findAll();
    Infirmier findById(Long id);
    Infirmier save(Infirmier value);
    void delete(Long id);
    Infirmier enregistrer(InfirmierForm form);
    void changerStatut(Long id);
}
