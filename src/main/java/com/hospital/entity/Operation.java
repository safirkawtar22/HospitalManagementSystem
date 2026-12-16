package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="operation")
public class Operation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="id_patient",nullable=false) private Patient patient; @ManyToOne(optional=false) @JoinColumn(name="id_medecin",nullable=false) private Medecin medecin; @ManyToOne(optional=false) @JoinColumn(name="id_salle",nullable=false) private Salle salle; @ManyToOne @JoinColumn(name="id_consultation") private Consultation consultation;
@NotBlank @Column(name="type_operation",nullable=false,length=150) private String typeOperation; @NotNull @Column(name="date_heure",nullable=false) private LocalDateTime dateHeure; @NotNull @Positive @Column(name="duree_minutes",nullable=false) private Integer dureeMinutes; @Column(length=30) private String statut="PLANIFIEE"; @Column(name="compte_rendu",columnDefinition="TEXT") private String compteRendu;
 public Operation() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Patient getPatient() { return patient; }
 public void setPatient(Patient value) { this.patient=value; }
 public Medecin getMedecin() { return medecin; }
 public void setMedecin(Medecin value) { this.medecin=value; }
 public Salle getSalle() { return salle; }
 public void setSalle(Salle value) { this.salle=value; }
 public Consultation getConsultation() { return consultation; }
 public void setConsultation(Consultation value) { this.consultation=value; }
 public String getTypeOperation() { return typeOperation; }
 public void setTypeOperation(String value) { this.typeOperation=value; }
 public LocalDateTime getDateHeure() { return dateHeure; }
 public void setDateHeure(LocalDateTime value) { this.dateHeure=value; }
 public Integer getDureeMinutes() { return dureeMinutes; }
 public void setDureeMinutes(Integer value) { this.dureeMinutes=value; }
 public String getStatut() { return statut; }
 public void setStatut(String value) { this.statut=value; }
 public String getCompteRendu() { return compteRendu; }
 public void setCompteRendu(String value) { this.compteRendu=value; }
}
