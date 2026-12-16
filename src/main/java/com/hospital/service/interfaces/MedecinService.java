package com.hospital.service.interfaces;

import com.hospital.dto.MedecinForm;
import com.hospital.entity.Medecin;

import java.util.List;

public interface MedecinService {
    List<Medecin> findAll();
    Medecin findById(Long id);
    Medecin save(Medecin value);
    void delete(Long id);
    Medecin enregistrer(MedecinForm form);
    void changerStatut(Long id);
}
