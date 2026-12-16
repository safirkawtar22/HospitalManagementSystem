package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
@Entity @Table(name="patient",uniqueConstraints=@UniqueConstraint(name="uk_patient_cin",columnNames="cin"))
public class Patient extends Personne {
 private LocalDate dateNaissance;
 @Column(length=20) private String sexe;
 @Column(length=255) private String adresse;
 @Column(name="groupe_sanguin",length=10) private String groupeSanguin;
 private Boolean actif=true;
 public Patient() { super(); }
 public LocalDate getDateNaissance(){return dateNaissance;} public void setDateNaissance(LocalDate value){dateNaissance=value;}
 public String getSexe(){return sexe;} public void setSexe(String value){sexe=value;}
 public String getAdresse(){return adresse;} public void setAdresse(String value){adresse=value;}
 public String getGroupeSanguin(){return groupeSanguin;} public void setGroupeSanguin(String value){groupeSanguin=value;}
 public Boolean getActif(){return actif;} public void setActif(Boolean value){actif=value;}
 @Override public String afficherResume(){return "Patient : "+super.afficherResume()+" — CIN "+getCin();}
}
