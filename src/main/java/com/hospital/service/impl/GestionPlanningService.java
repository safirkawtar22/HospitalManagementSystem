package com.hospital.service.impl;

import com.hospital.entity.*;
import com.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

/** Centralise les contrôles transversaux de disponibilité et les transitions d'état. */
@Service
public class GestionPlanningService {
    private final RendezVousRepository rendezVousRepository;
    private final OperationRepository operationRepository;
    private final DisponibiliteRepository disponibiliteRepository;
    private final OperationInfirmierRepository operationInfirmierRepository;
    private final ConsultationRepository consultationRepository;
    private final DossierPatientRepository dossierPatientRepository;
    private final MedecinRepository medecinRepository;
    private final PatientRepository patientRepository;
    private final SalleRepository salleRepository;
    private final InfirmierRepository infirmierRepository;

    public GestionPlanningService(RendezVousRepository rendezVousRepository,
            OperationRepository operationRepository, DisponibiliteRepository disponibiliteRepository,
            OperationInfirmierRepository operationInfirmierRepository,
            ConsultationRepository consultationRepository, DossierPatientRepository dossierPatientRepository,
            MedecinRepository medecinRepository,
            PatientRepository patientRepository, SalleRepository salleRepository,
            InfirmierRepository infirmierRepository) {
        this.rendezVousRepository = rendezVousRepository;
        this.operationRepository = operationRepository;
        this.disponibiliteRepository = disponibiliteRepository;
        this.operationInfirmierRepository = operationInfirmierRepository;
        this.consultationRepository = consultationRepository;
        this.dossierPatientRepository = dossierPatientRepository;
        this.medecinRepository = medecinRepository;
        this.patientRepository = patientRepository;
        this.salleRepository = salleRepository;
        this.infirmierRepository = infirmierRepository;
    }

    @Transactional
    public RendezVous planifierRendezVous(RendezVous rdv) {
        verifierActiviteFuture(rdv.getDateHeure(), rdv.getDureeMinutes());
        verifierActifs(rdv.getPatient(), rdv.getMedecin(), rdv.getSalle());
        verifierTypeSalle(rdv.getSalle(), false);
        verifierDisponibiliteMedecin(rdv.getMedecin(), rdv.getDateHeure(), rdv.getDureeMinutes());
        verifierConflits(rdv.getPatient(), rdv.getMedecin(), rdv.getSalle(), rdv.getInfirmier(),
                rdv.getDateHeure(), rdv.getDureeMinutes(), false, rdv.getId());
        if (rdv.getInfirmier() != null) {
            if (!Boolean.TRUE.equals(rdv.getInfirmier().getActif())) throw new IllegalStateException("Un infirmier inactif ne peut pas être affecté.");
            verifierSpecialite(rdv.getMedecin(), rdv.getInfirmier());
        }
        if (rdv.getStatut() == null || rdv.getStatut().isBlank()) rdv.setStatut("PLANIFIE");
        return rendezVousRepository.save(rdv);
    }

    @Transactional
    public RendezVous confirmerRendezVous(Long id) {
        RendezVous rdv = rendezVousRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Rendez-vous introuvable"));
        if (!"PLANIFIE".equalsIgnoreCase(rdv.getStatut())) throw new IllegalStateException("Seul un rendez-vous planifié peut être confirmé.");
        rdv.setStatut("CONFIRME");
        return rendezVousRepository.save(rdv);
    }

    @Transactional
    public void annulerRendezVous(Long id) {
        RendezVous rdv = rendezVousRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Rendez-vous introuvable"));
        if ("TERMINE".equalsIgnoreCase(rdv.getStatut()) || "ANNULE".equalsIgnoreCase(rdv.getStatut()))
            throw new IllegalStateException("Ce rendez-vous terminé ou déjà annulé ne peut pas être annulé.");
        rdv.setStatut("ANNULE");
        rendezVousRepository.save(rdv);
    }

    @Transactional
    public Consultation enregistrerConsultation(Consultation consultation) {
        RendezVous rdv = consultation.getRendezVous();
        if (rdv == null || rdv.getId() == null) throw new IllegalArgumentException("Un rendez-vous confirmé est obligatoire.");
        rdv = rendezVousRepository.findById(rdv.getId()).orElseThrow(() -> new NoSuchElementException("Rendez-vous introuvable"));
        if (!"CONFIRME".equalsIgnoreCase(rdv.getStatut())) throw new IllegalStateException("La consultation exige un rendez-vous confirmé.");
        final Long rendezVousId = rdv.getId();
        final Long patientId = rdv.getPatient().getId();
        if (consultationRepository.findAll().stream().anyMatch(c -> c.getRendezVous().getId().equals(rendezVousId)))
            throw new IllegalStateException("Une consultation existe déjà pour ce rendez-vous.");
        DossierPatient dossier = dossierPatientRepository.findAll().stream()
                .filter(d -> d.getPatient().getId().equals(patientId)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Le dossier médical du patient est introuvable."));
        consultation.setRendezVous(rdv);
        consultation.setDossier(dossier);
        consultation.setMedecin(rdv.getMedecin());
        if (consultation.getDateConsultation() == null) consultation.setDateConsultation(LocalDateTime.now());
        Consultation saved = consultationRepository.save(consultation);
        rdv.setStatut("TERMINE");
        rendezVousRepository.save(rdv);
        return saved;
    }

    @Transactional
    public Operation planifierOperation(Operation operation, List<Long> infirmierIds) {
        if (infirmierIds == null || infirmierIds.isEmpty()) throw new IllegalArgumentException("Une opération exige au moins un infirmier.");
        verifierActiviteFuture(operation.getDateHeure(), operation.getDureeMinutes());
        verifierActifs(operation.getPatient(), operation.getMedecin(), operation.getSalle());
        if (operation.getConsultation() != null) {
            Consultation source = consultationRepository.findById(operation.getConsultation().getId())
                    .orElseThrow(() -> new NoSuchElementException("Consultation liée introuvable"));
            if (!same(operation.getPatient(), source.getRendezVous().getPatient()) || !same(operation.getMedecin(), source.getMedecin()))
                throw new IllegalStateException("L'opération doit concerner le patient et le médecin de la consultation liée.");
            operation.setConsultation(source);
        }
        verifierTypeSalle(operation.getSalle(), true);
        verifierDisponibiliteMedecin(operation.getMedecin(), operation.getDateHeure(), operation.getDureeMinutes());
        verifierConflits(operation.getPatient(), operation.getMedecin(), operation.getSalle(), null,
                operation.getDateHeure(), operation.getDureeMinutes(), true, operation.getId());
        List<Infirmier> equipe = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(infirmierIds)) {
            Infirmier infirmier = infirmierRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Infirmier introuvable: " + id));
            if (!Boolean.TRUE.equals(infirmier.getActif())) throw new IllegalStateException("Un infirmier inactif ne peut pas être affecté.");
            verifierSpecialite(operation.getMedecin(), infirmier);
            verifierConflits(operation.getPatient(), operation.getMedecin(), operation.getSalle(), infirmier,
                    operation.getDateHeure(), operation.getDureeMinutes(), true, operation.getId());
            equipe.add(infirmier);
        }
        if (operation.getStatut() == null || operation.getStatut().isBlank()) operation.setStatut("PLANIFIEE");
        Operation saved = operationRepository.save(operation);
        for (Infirmier infirmier : equipe) {
            OperationInfirmier affectation = new OperationInfirmier();
            affectation.setOperation(saved);
            affectation.setInfirmier(infirmier);
            affectation.setRoleDansOperation("Équipe opératoire");
            operationInfirmierRepository.save(affectation);
        }
        return saved;
    }

    @Transactional
    public Operation demarrerOperation(Long id) {
        Operation operation = operationRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Opération introuvable"));
        if (!"PLANIFIEE".equalsIgnoreCase(operation.getStatut())) throw new IllegalStateException("Seule une opération planifiée peut démarrer.");
        operation.setStatut("EN_COURS");
        return operationRepository.save(operation);
    }

    @Transactional
    public void annulerOperation(Long id) {
        Operation operation = operationRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Opération introuvable"));
        if (!"PLANIFIEE".equalsIgnoreCase(operation.getStatut()))
            throw new IllegalStateException("Seule une opération planifiée peut être annulée.");
        operation.setStatut("ANNULEE");
        operationRepository.save(operation);
    }

    @Transactional
    public Operation terminerOperation(Long id, String compteRendu) {
        Operation operation = operationRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Opération introuvable"));
        if (!"EN_COURS".equalsIgnoreCase(operation.getStatut())) throw new IllegalStateException("L'opération doit être démarrée avant d'être terminée.");
        if (compteRendu == null || compteRendu.isBlank()) throw new IllegalArgumentException("Le compte rendu est obligatoire pour terminer une opération.");
        operation.setCompteRendu(compteRendu);
        operation.setStatut("TERMINEE");
        Operation saved = operationRepository.save(operation);
        return saved;
    }

    private void verifierConflits(Patient patient, Medecin medecin, Salle salle, Infirmier infirmier,
            LocalDateTime debut, int duree, boolean ignorerRendezVous, Long idIgnore) {
        LocalDateTime fin = debut.plusMinutes(duree);
        for (RendezVous r : rendezVousRepository.findAll()) {
            if (Set.of("ANNULE", "ANNULEE", "TERMINE").contains(upper(r.getStatut()))) continue;
            if (idIgnore != null && !ignorerRendezVous && idIgnore.equals(r.getId())) continue;
            if (overlap(debut, fin, r.getDateHeure(), r.getDateHeure().plusMinutes(r.getDureeMinutes()))) {
                if (same(patient, r.getPatient())) conflit("patient");
                if (same(medecin, r.getMedecin())) conflit("médecin");
                if (same(salle, r.getSalle())) conflit("salle");
                if (infirmier != null && same(infirmier, r.getInfirmier())) conflit("infirmier");
            }
        }
        for (Operation o : operationRepository.findAll()) {
            if (Set.of("ANNULEE", "TERMINEE").contains(upper(o.getStatut()))) continue;
            if (idIgnore != null && ignorerRendezVous && idIgnore.equals(o.getId())) continue;
            if (overlap(debut, fin, o.getDateHeure(), o.getDateHeure().plusMinutes(o.getDureeMinutes()))) {
                if (same(patient, o.getPatient())) conflit("patient");
                if (same(medecin, o.getMedecin())) conflit("médecin");
                if (same(salle, o.getSalle())) conflit("salle");
                if (infirmier != null && operationInfirmierRepository.findAll().stream().anyMatch(a -> same(o, a.getOperation()) && same(infirmier, a.getInfirmier()))) conflit("infirmier");
            }
        }
        if (infirmier != null) {
            for (RendezVous r : rendezVousRepository.findAll()) {
                if (!Set.of("ANNULE", "ANNULEE", "TERMINE").contains(upper(r.getStatut())) && same(infirmier, r.getInfirmier())
                        && overlap(debut, fin, r.getDateHeure(), r.getDateHeure().plusMinutes(r.getDureeMinutes()))) conflit("infirmier");
            }
        }
    }

    private void verifierDisponibiliteMedecin(Medecin medecin, LocalDateTime debut, int duree) {
        if (debut == null) throw new IllegalArgumentException("La date et l'heure sont obligatoires.");
        String jour = debut.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.FRENCH);
        if (!debut.toLocalDate().equals(debut.plusMinutes(duree).toLocalDate())) throw new IllegalArgumentException("Une activité doit se terminer le même jour.");
        LocalTime heureFin = debut.toLocalTime().plusMinutes(duree);
        boolean disponible = disponibiliteRepository.findAll().stream()
                .filter(d -> same(medecin, d.getMedecin()))
                .filter(d -> normalize(d.getJour()).equals(normalize(jour)) || normalize(d.getJour()).equals(normalize(debut.getDayOfWeek().name())))
                .anyMatch(d -> !debut.toLocalTime().isBefore(d.getHeureDebut()) && !heureFin.isAfter(d.getHeureFin()));
        if (!disponible) throw new IllegalStateException("Le créneau est en dehors des disponibilités hebdomadaires du médecin.");
    }

    private void verifierActifs(Patient patient, Medecin medecin, Salle salle) {
        if (patient == null || medecin == null || salle == null) throw new IllegalArgumentException("Patient, médecin et salle sont obligatoires.");
        Patient p = patientRepository.findById(patient.getId()).orElseThrow(() -> new NoSuchElementException("Patient introuvable"));
        Medecin m = medecinRepository.findById(medecin.getId()).orElseThrow(() -> new NoSuchElementException("Médecin introuvable"));
        Salle s = salleRepository.findById(salle.getId()).orElseThrow(() -> new NoSuchElementException("Salle introuvable"));
        if (!Boolean.TRUE.equals(p.getActif()) || !Boolean.TRUE.equals(m.getActif()) || !Boolean.TRUE.equals(s.getActif())) throw new IllegalStateException("Un patient, médecin ou salle inactif ne peut pas être réservé.");
    }

    private void verifierTypeSalle(Salle salle, boolean operation) {
        String type = normalize(salle.getType());
        boolean conforme = operation ? type.contains("BLOC") || type.contains("OPERATOIRE") : type.contains("CONSULT");
        if (!conforme) throw new IllegalStateException(operation ? "Une opération doit se dérouler dans un bloc opératoire." : "Un rendez-vous doit se dérouler dans une salle de consultation.");
    }

    private void verifierSpecialite(Medecin medecin, Infirmier infirmier) {
        if (medecin.getSpecialite() == null || infirmier.getSpecialite() == null || !same(medecin.getSpecialite(), infirmier.getSpecialite()))
            throw new IllegalStateException("L'infirmier doit avoir la même spécialité que le médecin.");
    }

    private void verifierActiviteFuture(LocalDateTime debut, Integer duree) {
        if (debut == null || !debut.isAfter(LocalDateTime.now())) throw new IllegalArgumentException("L'activité doit être planifiée dans le futur.");
        if (duree == null || duree <= 0) throw new IllegalArgumentException("La durée doit être supérieure à zéro.");
    }
    private boolean overlap(LocalDateTime a1, LocalDateTime a2, LocalDateTime b1, LocalDateTime b2) { return a1.isBefore(b2) && b1.isBefore(a2); }
    private boolean same(Object a, Object b) { return a != null && b != null && Objects.equals(entityId(a), entityId(b)); }
    private Long entityId(Object value) {
        if (value instanceof Patient x) return x.getId();
        if (value instanceof Medecin x) return x.getId();
        if (value instanceof Salle x) return x.getId();
        if (value instanceof Infirmier x) return x.getId();
        if (value instanceof Operation x) return x.getId();
        if (value instanceof Specialite x) return x.getId();
        if (value instanceof RendezVous x) return x.getId();
        return null;
    }
    private String upper(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT); }
    private String normalize(String value) { return value == null ? "" : java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT).trim(); }
    private void conflit(String ressource) { throw new IllegalStateException("Conflit de planning : le/la " + ressource + " est déjà occupé(e) sur ce créneau."); }
}
