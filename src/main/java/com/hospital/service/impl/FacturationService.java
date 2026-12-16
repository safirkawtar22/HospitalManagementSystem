package com.hospital.service.impl;

import com.hospital.entity.Consultation;
import com.hospital.entity.Operation;
import com.hospital.entity.Paiement;
import com.hospital.entity.Patient;
import com.hospital.repository.ConsultationRepository;
import com.hospital.repository.OperationRepository;
import com.hospital.repository.PaiementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FacturationService {
    private static final List<String> MODES_PAIEMENT = List.of("ESPECES", "CARTE", "VIREMENT", "CHEQUE");
    private static final BigDecimal MONTANT_MAXIMUM = new BigDecimal("999999.99");
    private static final DateTimeFormatter DATE_NUMERO = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PaiementRepository paiements;
    private final ConsultationRepository consultations;
    private final OperationRepository operations;

    public FacturationService(PaiementRepository paiements, ConsultationRepository consultations,
            OperationRepository operations) {
        this.paiements = paiements;
        this.consultations = consultations;
        this.operations = operations;
    }

    @Transactional
    public List<Paiement> lignesPaiement() {
        creerPaiementsManquants();
        return paiements.findAll().stream()
                .sorted(Comparator.comparing(Paiement::getId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Paiement> recus() {
        return paiements.findAll().stream()
                .filter(paiement -> Boolean.TRUE.equals(paiement.getPaye()))
                .sorted(Comparator.comparing(Paiement::getDatePaiement,
                        Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder())))
                .toList();
    }

    @Transactional
    public Paiement reglerPaiement(Long id, BigDecimal montant, String mode) {
        Paiement paiement = trouverPaiement(id);
        if (Boolean.TRUE.equals(paiement.getPaye())) throw new IllegalStateException("Ce paiement est déjà réglé.");
        verifierMontant(montant);
        paiement.setMontant(arrondir(montant));
        paiement.setModePaiement(normaliserMode(mode));
        paiement.setDatePaiement(LocalDateTime.now());
        paiement.setPaye(true);
        if (paiement.getNumeroFacture() == null) attribuerNumeroFacture(paiement);
        return paiements.save(paiement);
    }

    @Transactional
    public Paiement emettreFacture(Long id, BigDecimal montant) {
        verifierMontant(montant);
        Paiement paiement = trouverPaiement(id);
        if (paiement.getNumeroFacture() != null) throw new IllegalStateException("Cette facture est déjà émise.");
        paiement.setMontant(arrondir(montant));
        attribuerNumeroFacture(paiement);
        return paiements.save(paiement);
    }

    @Transactional(readOnly = true)
    public Paiement trouverPaiement(Long id) {
        return paiements.findById(id).orElseThrow(() -> new NoSuchElementException("Paiement introuvable."));
    }

    public String numeroRecu(Paiement paiement) {
        return String.format(Locale.ROOT, "REC-%06d", paiement.getId());
    }

    public String prestation(Paiement paiement) {
        if (paiement.getConsultation() != null) {
            LocalDateTime date = paiement.getConsultation().getDateConsultation();
            return "Consultation du " + (date == null ? "date inconnue" : date.format(DATE));
        }
        if (paiement.getOperation() != null) return "Opération : " + paiement.getOperation().getTypeOperation();
        return "Non renseigné";
    }

    public String formaterMontant(BigDecimal montant) {
        if (montant == null) return "Non renseigné";
        return String.format(Locale.FRANCE, "%,.2f DH", montant);
    }

    private void creerPaiementsManquants() {
        List<Paiement> existants = paiements.findAll();
        Set<Long> consultationsFacturees = existants.stream()
                .map(Paiement::getConsultation).filter(Objects::nonNull).map(Consultation::getId)
                .collect(Collectors.toSet());
        Set<Long> operationsFacturees = existants.stream()
                .map(Paiement::getOperation).filter(Objects::nonNull).map(Operation::getId)
                .collect(Collectors.toSet());

        consultations.findAll().stream()
                .filter(c -> !consultationsFacturees.contains(c.getId()))
                .filter(c -> c.getDossier() != null && c.getDossier().getPatient() != null)
                .forEach(c -> paiements.save(nouveauPaiement(c.getDossier().getPatient(), c, null)));

        operations.findAll().stream()
                .filter(o -> "TERMINEE".equalsIgnoreCase(o.getStatut()))
                .filter(o -> !operationsFacturees.contains(o.getId()))
                .filter(o -> o.getPatient() != null)
                .forEach(o -> paiements.save(nouveauPaiement(o.getPatient(), null, o)));
    }

    private Paiement nouveauPaiement(Patient patient, Consultation consultation, Operation operation) {
        Paiement paiement = new Paiement();
        paiement.setPatient(patient);
        paiement.setConsultation(consultation);
        paiement.setOperation(operation);
        paiement.setPaye(false);
        return paiement;
    }

    private void attribuerNumeroFacture(Paiement paiement) {
        paiement.setNumeroFacture("FAC-" + LocalDate.now().format(DATE_NUMERO) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        paiement.setDateEmission(LocalDateTime.now());
    }

    private String normaliserMode(String mode) {
        String normalise = mode == null ? "" : mode.trim().toUpperCase(Locale.ROOT);
        if (!MODES_PAIEMENT.contains(normalise)) throw new IllegalArgumentException("Mode de paiement invalide.");
        return normalise;
    }

    private BigDecimal arrondir(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP);
    }

    private void verifierMontant(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0 || montant.compareTo(MONTANT_MAXIMUM) > 0)
            throw new IllegalArgumentException("Le montant doit être compris entre 0,01 et 999 999,99 DH.");
    }
}
