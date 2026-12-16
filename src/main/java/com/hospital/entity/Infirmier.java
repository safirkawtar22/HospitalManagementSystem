package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
@Entity @Table(name="infirmier")
public class Infirmier extends Personne {
 @NotBlank @Column(nullable=false,unique=true,length=50) private String matricule;
 private Boolean actif=true;
 @ManyToOne(optional=false) @JoinColumn(name="id_specialite",nullable=false) private Specialite specialite;
 public Infirmier(){super();}
 public String getMatricule(){return matricule;} public void setMatricule(String value){matricule=value;}
 public Boolean getActif(){return actif;} public void setActif(Boolean value){actif=value;}
 public Specialite getSpecialite(){return specialite;} public void setSpecialite(Specialite value){specialite=value;}
 @Override public String afficherResume(){return "Infirmier(ère) "+super.afficherResume()+" — "+(specialite==null?"spécialité non définie":specialite.getLibelle());}
}
