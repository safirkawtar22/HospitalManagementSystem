package com.hospital.service.impl;

import com.hospital.entity.Consultation;
import com.hospital.entity.LigneOrdonnance;
import com.hospital.entity.Ordonnance;
import com.hospital.repository.ConsultationRepository;
import com.hospital.repository.OrdonnanceRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrdonnanceService {
    private static final int MAX_LIGNES = 20;
    private static final DateTimeFormatter DATE_NUMERO = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrdonnanceRepository ordonnances;
    private final ConsultationRepository consultations;

    public OrdonnanceService(OrdonnanceRepository ordonnances, ConsultationRepository consultations) {
        this.ordonnances = ordonnances;
        this.consultations = consultations;
    }

    @Transactional(readOnly = true)
    public List<Ordonnance> historique(Long medecinId) {
        return ordonnances.findByConsultationMedecinIdOrderByDateCreationDesc(medecinId);
    }

    @Transactional(readOnly = true)
    public List<Consultation> consultationsSansOrdonnance(Long medecinId) {
        Set<Long> dejaRedigees = historique(medecinId).stream()
                .map(o -> o.getConsultation().getId()).collect(Collectors.toSet());
        return consultations.findByMedecinIdOrderByDateConsultationDesc(medecinId).stream()
                .filter(c -> !dejaRedigees.contains(c.getId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Ordonnance> ordonnanceDeConsultation(Long consultationId, Long medecinId) {
        consultationDuMedecin(consultationId, medecinId);
        return ordonnances.findByConsultationId(consultationId);
    }

    @Transactional(readOnly = true)
    public Consultation consultationDuMedecin(Long consultationId, Long medecinId) {
        Consultation consultation = consultations.findById(consultationId)
                .orElseThrow(() -> new NoSuchElementException("Consultation introuvable"));
        if (!medecinId.equals(consultation.getMedecin().getId()))
            throw new AccessDeniedException("Consultation hors de votre périmètre.");
        return consultation;
    }

    @Transactional(readOnly = true)
    public Ordonnance ordonnanceDuMedecin(Long id, Long medecinId) {
        Ordonnance ordonnance = ordonnances.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Ordonnance introuvable"));
        if (!medecinId.equals(ordonnance.getConsultation().getMedecin().getId()))
            throw new AccessDeniedException("Ordonnance hors de votre périmètre.");
        return ordonnance;
    }

    @Transactional
    public Ordonnance creer(Long consultationId, Long medecinId, List<LigneOrdonnance> lignes, boolean valider) {
        Consultation consultation = consultationDuMedecin(consultationId, medecinId);
        if (ordonnances.findByConsultationId(consultationId).isPresent())
            throw new IllegalStateException("Une ordonnance existe déjà pour cette consultation.");
        Ordonnance ordonnance = new Ordonnance();
        ordonnance.setConsultation(consultation);
        ordonnance.setNumeroOrdonnance(genererNumero());
        ordonnance.setDateCreation(LocalDateTime.now());
        return enregistrer(ordonnance, lignes, valider);
    }

    @Transactional
    public Ordonnance enregistrerBrouillon(Long id, Long medecinId, List<LigneOrdonnance> lignes, boolean valider) {
        Ordonnance ordonnance = ordonnanceDuMedecin(id, medecinId);
        if (ordonnance.estValidee()) throw new IllegalStateException("Une ordonnance validée ne peut plus être modifiée.");
        return enregistrer(ordonnance, lignes, valider);
    }

    public List<LigneOrdonnance> lignesDepuisFormulaire(List<String> noms, List<String> posologies,
            List<String> durees, List<String> instructions) {
        List<LigneOrdonnance> lignes = new ArrayList<>();
        int nombre = noms == null ? 0 : noms.size();
        for (int i = 0; i < nombre; i++) {
            String nom = valeur(noms, i);
            String posologie = valeur(posologies, i);
            String duree = valeur(durees, i);
            String consigne = valeur(instructions, i);
            if (nom.isEmpty() && posologie.isEmpty() && duree.isEmpty() && consigne.isEmpty()) continue;
            if (nom.isEmpty() || posologie.isEmpty())
                throw new IllegalArgumentException("Chaque médicament doit avoir un nom et une posologie.");
            if (nom.length() > 150 || posologie.length() > 255 || duree.length() > 100)
                throw new IllegalArgumentException("Un champ de médicament dépasse la longueur autorisée.");
            LigneOrdonnance ligne = new LigneOrdonnance();
            ligne.setNomMedicament(nom);
            ligne.setPosologie(posologie);
            ligne.setDuree(duree.isEmpty() ? null : duree);
            ligne.setInstructions(consigne.isEmpty() ? null : consigne);
            lignes.add(ligne);
        }
        return lignes;
    }

    private Ordonnance enregistrer(Ordonnance ordonnance, List<LigneOrdonnance> lignes, boolean valider) {
        if (lignes.size() > MAX_LIGNES)
            throw new IllegalArgumentException("Une ordonnance ne peut pas dépasser " + MAX_LIGNES + " médicaments.");
        ordonnance.getLignes().clear();
        for (LigneOrdonnance ligne : lignes) {
            ligne.setOrdonnance(ordonnance);
            ordonnance.getLignes().add(ligne);
        }
        if (valider) {
            if (ordonnance.getLignes().isEmpty())
                throw new IllegalStateException("Ajoutez au moins un médicament avant de valider l'ordonnance.");
            ordonnance.setStatut(Ordonnance.VALIDEE);
            ordonnance.setDateValidation(LocalDateTime.now());
        }
        return ordonnances.save(ordonnance);
    }

    private String valeur(List<String> valeurs, int index) {
        if (valeurs == null || index >= valeurs.size() || valeurs.get(index) == null) return "";
        return valeurs.get(index).trim();
    }

    private String genererNumero() {
        return "ORD-" + LocalDate.now().format(DATE_NUMERO) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
