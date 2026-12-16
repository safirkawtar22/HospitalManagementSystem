package com.hospital.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="paiement")
public class Paiement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="id_patient",nullable=false) private Patient patient;
 @OneToOne @JoinColumn(name="id_consultation",unique=true) private Consultation consultation;
 @OneToOne @JoinColumn(name="id_operation",unique=true) private Operation operation;
 @Column(name="numero_facture",unique=true,length=50) private String numeroFacture;
 @Column(name="date_emission") private LocalDateTime dateEmission;
 @DecimalMin("0.00") @Column(precision=10,scale=2) private BigDecimal montant;
 private Boolean paye=false;
 @Column(name="mode_paiement",length=50) private String modePaiement;
 @Column(name="date_paiement") private LocalDateTime datePaiement;

 public Paiement() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Patient getPatient() { return patient; }
 public void setPatient(Patient value) { this.patient=value; }
 public Consultation getConsultation() { return consultation; }
 public void setConsultation(Consultation value) { this.consultation=value; }
 public Operation getOperation() { return operation; }
 public void setOperation(Operation value) { this.operation=value; }
 public String getNumeroFacture() { return numeroFacture; }
 public void setNumeroFacture(String value) { this.numeroFacture=value; }
 public LocalDateTime getDateEmission() { return dateEmission; }
 public void setDateEmission(LocalDateTime value) { this.dateEmission=value; }
 public BigDecimal getMontant() { return montant; }
 public void setMontant(BigDecimal value) { this.montant=value; }
 public Boolean getPaye() { return paye; }
 public void setPaye(Boolean value) { this.paye=value; }
 public String getModePaiement() { return modePaiement; }
 public void setModePaiement(String value) { this.modePaiement=value; }
 public LocalDateTime getDatePaiement() { return datePaiement; }
 public void setDatePaiement(LocalDateTime value) { this.datePaiement=value; }
}
