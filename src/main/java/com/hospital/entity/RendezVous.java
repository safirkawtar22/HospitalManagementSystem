package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="rendez_vous")
public class RendezVous {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="id_patient",nullable=false) private Patient patient; @ManyToOne(optional=false) @JoinColumn(name="id_medecin",nullable=false) private Medecin medecin; @ManyToOne(optional=false) @JoinColumn(name="id_salle",nullable=false) private Salle salle; @ManyToOne @JoinColumn(name="id_infirmier") private Infirmier infirmier;
@NotNull @Column(name="date_heure",nullable=false) private LocalDateTime dateHeure; @NotNull @Positive @Column(name="duree_minutes",nullable=false) private Integer dureeMinutes; @Column(columnDefinition="TEXT") private String motif; @Column(length=30) private String statut="PLANIFIE";
 public RendezVous() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Patient getPatient() { return patient; }
 public void setPatient(Patient value) { this.patient=value; }
 public Medecin getMedecin() { return medecin; }
 public void setMedecin(Medecin value) { this.medecin=value; }
 public Salle getSalle() { return salle; }
 public void setSalle(Salle value) { this.salle=value; }
 public Infirmier getInfirmier() { return infirmier; }
 public void setInfirmier(Infirmier value) { this.infirmier=value; }
 public LocalDateTime getDateHeure() { return dateHeure; }
 public void setDateHeure(LocalDateTime value) { this.dateHeure=value; }
 public Integer getDureeMinutes() { return dureeMinutes; }
 public void setDureeMinutes(Integer value) { this.dureeMinutes=value; }
 public String getMotif() { return motif; }
 public void setMotif(String value) { this.motif=value; }
 public String getStatut() { return statut; }
 public void setStatut(String value) { this.statut=value; }
}
