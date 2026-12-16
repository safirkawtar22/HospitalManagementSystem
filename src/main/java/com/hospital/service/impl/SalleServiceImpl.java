package com.hospital.service.impl;

import com.hospital.dto.SalleForm;
import com.hospital.entity.Salle;
import com.hospital.repository.SalleRepository;
import com.hospital.service.interfaces.SalleService;
import com.hospital.util.Saisie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class SalleServiceImpl implements SalleService {
    private static final Set<String> TYPES = Set.of("CONSULTATION", "BLOC_OPERATOIRE", "HOSPITALISATION");
    private final SalleRepository repository;

    public SalleServiceImpl(SalleRepository repository) { this.repository = repository; }

    public List<Salle> findAll() { return repository.findAll(); }

    public Salle findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new java.util.NoSuchElementException("Salle introuvable: " + id));
    }

    public Salle save(Salle value) { return repository.save(value); }

    public void delete(Long id) { repository.deleteById(id); }

    @Transactional
    public Salle enregistrer(SalleForm form) {
        String numero = Saisie.obligatoire(form.getNumero(), 30, "Le numéro de salle est obligatoire.");
        boolean numeroDejaUtilise = repository.findAll().stream()
                .anyMatch(s -> s.getNumero().equalsIgnoreCase(numero) && !s.getId().equals(form.getId()));
        if (numeroDejaUtilise) throw new IllegalArgumentException("Ce numéro de salle existe déjà.");

        String type = Saisie.obligatoire(form.getType(), 50, "Le type de salle est obligatoire.");
        if (!TYPES.contains(type)) throw new IllegalArgumentException("Le type de salle est invalide.");
        if (form.getEtage() != null && form.getEtage() < 0) throw new IllegalArgumentException("L'étage ne peut pas être négatif.");
        if (form.getCapacite() != null && form.getCapacite() < 1) throw new IllegalArgumentException("La capacité doit être d'au moins 1.");

        Salle salle = form.getId() == null ? new Salle() : findById(form.getId());
        salle.setNumero(numero);
        salle.setType(type);
        salle.setEtage(form.getEtage());
        salle.setCapacite(form.getCapacite());
        salle.setActif(form.isActif());
        return repository.save(salle);
    }

    @Transactional
    public void changerStatut(Long id) {
        Salle salle = findById(id);
        salle.setActif(!Boolean.TRUE.equals(salle.getActif()));
        repository.save(salle);
    }
}
