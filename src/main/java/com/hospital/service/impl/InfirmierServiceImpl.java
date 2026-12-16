package com.hospital.service.impl;

import com.hospital.dto.InfirmierForm;
import com.hospital.entity.Infirmier;
import com.hospital.entity.Specialite;
import com.hospital.repository.InfirmierRepository;
import com.hospital.repository.SpecialiteRepository;
import com.hospital.service.interfaces.InfirmierService;
import com.hospital.util.Saisie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InfirmierServiceImpl implements InfirmierService {
    private final InfirmierRepository repository;
    private final SpecialiteRepository specialites;

    public InfirmierServiceImpl(InfirmierRepository repository, SpecialiteRepository specialites) {
        this.repository = repository;
        this.specialites = specialites;
    }

    public List<Infirmier> findAll() { return repository.findAll(); }

    public Infirmier findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Infirmier introuvable: " + id));
    }

    public Infirmier save(Infirmier value) { return repository.save(value); }

    public void delete(Long id) { repository.deleteById(id); }

    @Transactional
    public Infirmier enregistrer(InfirmierForm form) {
        String matricule = Saisie.obligatoire(form.getMatricule(), 50, "Le matricule est obligatoire.");
        boolean matriculeDejaUtilise = repository.findAll().stream()
                .anyMatch(i -> i.getMatricule().equalsIgnoreCase(matricule) && !i.getId().equals(form.getId()));
        if (matriculeDejaUtilise) throw new IllegalArgumentException("Ce matricule existe déjà.");

        Specialite specialite = findSpecialite(form.getSpecialiteId());
        Infirmier infirmier = form.getId() == null ? new Infirmier() : findById(form.getId());
        infirmier.setNom(Saisie.obligatoire(form.getNom(), 100, "Le nom est obligatoire."));
        infirmier.setPrenom(Saisie.obligatoire(form.getPrenom(), 100, "Le prénom est obligatoire."));
        infirmier.setCin(Saisie.optionnel(form.getCin(), 20));
        infirmier.setTelephone(Saisie.optionnel(form.getTelephone(), 20));
        infirmier.setEmail(Saisie.email(form.getEmail()));
        infirmier.setMatricule(matricule);
        infirmier.setSpecialite(specialite);
        infirmier.setActif(form.isActif());
        return repository.save(infirmier);
    }

    @Transactional
    public void changerStatut(Long id) {
        Infirmier infirmier = findById(id);
        infirmier.setActif(!Boolean.TRUE.equals(infirmier.getActif()));
        repository.save(infirmier);
    }

    private Specialite findSpecialite(Long id) {
        if (id == null) throw new IllegalArgumentException("La spécialité est obligatoire.");
        return specialites.findById(id).orElseThrow(() -> new IllegalArgumentException("Spécialité introuvable."));
    }
}
