package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="consultation")
public class Consultation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="id_dossier",nullable=false) private DossierPatient dossier; @ManyToOne(optional=false) @JoinColumn(name="id_medecin",nullable=false) private Medecin medecin; @OneToOne(optional=false) @JoinColumn(name="id_rdv",nullable=false,unique=true) private RendezVous rendezVous;
@NotNull @Column(name="date_consultation",nullable=false) private LocalDateTime dateConsultation; @Column(columnDefinition="TEXT") private String diagnostic; @Column(columnDefinition="TEXT") private String prescription; @Column(columnDefinition="TEXT") private String observations;
 public Consultation() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public DossierPatient getDossier() { return dossier; }
 public void setDossier(DossierPatient value) { this.dossier=value; }
 public Medecin getMedecin() { return medecin; }
 public void setMedecin(Medecin value) { this.medecin=value; }
 public RendezVous getRendezVous() { return rendezVous; }
 public void setRendezVous(RendezVous value) { this.rendezVous=value; }
 public LocalDateTime getDateConsultation() { return dateConsultation; }
 public void setDateConsultation(LocalDateTime value) { this.dateConsultation=value; }
 public String getDiagnostic() { return diagnostic; }
 public void setDiagnostic(String value) { this.diagnostic=value; }
 public String getPrescription() { return prescription; }
 public void setPrescription(String value) { this.prescription=value; }
 public String getObservations() { return observations; }
 public void setObservations(String value) { this.observations=value; }
}
