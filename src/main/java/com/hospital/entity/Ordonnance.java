package com.hospital.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="ordonnance")
public class Ordonnance {
 public static final String BROUILLON = "BROUILLON";
 public static final String VALIDEE = "VALIDEE";

 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="id_consultation",nullable=false,unique=true) private Consultation consultation;
 @Column(name="numero_ordonnance",nullable=false,unique=true,length=50) private String numeroOrdonnance;
 @Column(name="date_creation",nullable=false) private LocalDateTime dateCreation;
 @Column(nullable=false,length=30) private String statut=BROUILLON;
 @Column(name="date_validation") private LocalDateTime dateValidation;
 @OneToMany(mappedBy="ordonnance",fetch=FetchType.EAGER,cascade=CascadeType.ALL,orphanRemoval=true) @OrderBy("id ASC")
 private List<LigneOrdonnance> lignes=new ArrayList<>();

 public Ordonnance() {}
 public boolean estValidee() { return VALIDEE.equals(statut); }
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Consultation getConsultation() { return consultation; }
 public void setConsultation(Consultation value) { this.consultation=value; }
 public String getNumeroOrdonnance() { return numeroOrdonnance; }
 public void setNumeroOrdonnance(String value) { this.numeroOrdonnance=value; }
 public LocalDateTime getDateCreation() { return dateCreation; }
 public void setDateCreation(LocalDateTime value) { this.dateCreation=value; }
 public String getStatut() { return statut; }
 public void setStatut(String value) { this.statut=value; }
 public LocalDateTime getDateValidation() { return dateValidation; }
 public void setDateValidation(LocalDateTime value) { this.dateValidation=value; }
 public List<LigneOrdonnance> getLignes() { return lignes; }
}
