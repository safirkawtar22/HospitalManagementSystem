package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="dossier_patient")
public class DossierPatient {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="id_patient",nullable=false,unique=true) private Patient patient;
@NotNull @Column(name="date_creation",nullable=false) private LocalDate dateCreation;
@Column(columnDefinition="TEXT") private String antecedents; @Column(columnDefinition="TEXT") private String allergies;
 public DossierPatient() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Patient getPatient() { return patient; }
 public void setPatient(Patient value) { this.patient=value; }
 public LocalDate getDateCreation() { return dateCreation; }
 public void setDateCreation(LocalDate value) { this.dateCreation=value; }
 public String getAntecedents() { return antecedents; }
 public void setAntecedents(String value) { this.antecedents=value; }
 public String getAllergies() { return allergies; }
 public void setAllergies(String value) { this.allergies=value; }
}
