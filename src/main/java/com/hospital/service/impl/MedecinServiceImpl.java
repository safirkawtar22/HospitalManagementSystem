package com.hospital.service.impl;

import com.hospital.dto.MedecinForm;
import com.hospital.entity.Medecin;
import com.hospital.entity.Specialite;
import com.hospital.repository.MedecinRepository;
import com.hospital.repository.SpecialiteRepository;
import com.hospital.service.interfaces.MedecinService;
import com.hospital.util.Saisie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedecinServiceImpl implements MedecinService {
    private final MedecinRepository repository;
    private final SpecialiteRepository specialites;

    public MedecinServiceImpl(MedecinRepository repository, SpecialiteRepository specialites) {
        this.repository = repository;
        this.specialites = specialites;
    }

    public List<Medecin> findAll() { return repository.findAll(); }

    public Medecin findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Medecin introuvable: " + id));
    }

    public Medecin save(Medecin value) { return repository.save(value); }

    public void delete(Long id) { repository.deleteById(id); }

    @Transactional
    public Medecin enregistrer(MedecinForm form) {
        String numeroOrdre = Saisie.obligatoire(form.getNumeroOrdre(), 50, "Le numéro d'ordre est obligatoire.");
        boolean numeroDejaUtilise = repository.findAll().stream()
                .anyMatch(m -> m.getNumeroOrdre().equalsIgnoreCase(numeroOrdre) && !m.getId().equals(form.getId()));
        if (numeroDejaUtilise) throw new IllegalArgumentException("Ce numéro d'ordre existe déjà.");

        Specialite specialite = findSpecialite(form.getSpecialiteId());
        Medecin medecin = form.getId() == null ? new Medecin() : findById(form.getId());
        medecin.setNom(Saisie.obligatoire(form.getNom(), 100, "Le nom est obligatoire."));
        medecin.setPrenom(Saisie.obligatoire(form.getPrenom(), 100, "Le prénom est obligatoire."));
        medecin.setCin(Saisie.optionnel(form.getCin(), 20));
        medecin.setTelephone(Saisie.optionnel(form.getTelephone(), 20));
        medecin.setEmail(Saisie.email(form.getEmail()));
        medecin.setNumeroOrdre(numeroOrdre);
        medecin.setSpecialite(specialite);
        medecin.setActif(form.isActif());
        return repository.save(medecin);
    }

    @Transactional
    public void changerStatut(Long id) {
        Medecin medecin = findById(id);
        medecin.setActif(!Boolean.TRUE.equals(medecin.getActif()));
        repository.save(medecin);
    }

    private Specialite findSpecialite(Long id) {
        if (id == null) throw new IllegalArgumentException("La spécialité est obligatoire.");
        return specialites.findById(id).orElseThrow(() -> new IllegalArgumentException("Spécialité introuvable."));
    }
}
