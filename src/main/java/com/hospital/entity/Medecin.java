package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
@Entity @Table(name="medecin")
public class Medecin extends Personne {
 @NotBlank @Column(name="numero_ordre",nullable=false,unique=true,length=50) private String numeroOrdre;
 private Boolean actif=true;
 @ManyToOne(optional=false) @JoinColumn(name="id_specialite",nullable=false) private Specialite specialite;
 public Medecin(){super();}
 public String getNumeroOrdre(){return numeroOrdre;} public void setNumeroOrdre(String value){numeroOrdre=value;}
 public Boolean getActif(){return actif;} public void setActif(Boolean value){actif=value;}
 public Specialite getSpecialite(){return specialite;} public void setSpecialite(Specialite value){specialite=value;}
 @Override public String afficherResume(){return "Dr "+super.afficherResume()+" — "+(specialite==null?"spécialité non définie":specialite.getLibelle());}
}
