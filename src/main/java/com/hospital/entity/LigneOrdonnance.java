package com.hospital.entity;

import jakarta.persistence.*;

@Entity @Table(name="ligne_ordonnance")
public class LigneOrdonnance {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="id_ordonnance",nullable=false) private Ordonnance ordonnance;
 @Column(name="nom_medicament",nullable=false,length=150) private String nomMedicament;
 @Column(nullable=false,length=255) private String posologie;
 @Column(length=100) private String duree;
 @Column(columnDefinition="TEXT") private String instructions;

 public LigneOrdonnance() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Ordonnance getOrdonnance() { return ordonnance; }
 public void setOrdonnance(Ordonnance value) { this.ordonnance=value; }
 public String getNomMedicament() { return nomMedicament; }
 public void setNomMedicament(String value) { this.nomMedicament=value; }
 public String getPosologie() { return posologie; }
 public void setPosologie(String value) { this.posologie=value; }
 public String getDuree() { return duree; }
 public void setDuree(String value) { this.duree=value; }
 public String getInstructions() { return instructions; }
 public void setInstructions(String value) { this.instructions=value; }
}
