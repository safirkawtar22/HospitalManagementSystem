package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="disponibilite")
public class Disponibilite {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="id_medecin",nullable=false) private Medecin medecin; @NotBlank @Column(nullable=false,length=20) private String jour; @NotNull @Column(name="heure_debut",nullable=false) private LocalTime heureDebut; @NotNull @Column(name="heure_fin",nullable=false) private LocalTime heureFin;
 public Disponibilite() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Medecin getMedecin() { return medecin; }
 public void setMedecin(Medecin value) { this.medecin=value; }
 public String getJour() { return jour; }
 public void setJour(String value) { this.jour=value; }
 public LocalTime getHeureDebut() { return heureDebut; }
 public void setHeureDebut(LocalTime value) { this.heureDebut=value; }
 public LocalTime getHeureFin() { return heureFin; }
 public void setHeureFin(LocalTime value) { this.heureFin=value; }
}
