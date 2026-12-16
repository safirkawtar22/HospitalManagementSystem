package com.hospital.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Données communes aux patients, médecins et infirmiers (aucune table supplémentaire). */
@MappedSuperclass
public abstract class Personne {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Column(nullable=false,length=100) private String nom;
    @NotBlank @Column(nullable=false,length=100) private String prenom;
    @Column(length=20) private String cin;
    @Column(length=20) private String telephone;
    @Email @Column(length=150) private String email;
    protected Personne() {}
    public Long getId(){return id;} public void setId(Long value){id=value;}
    public String getNom(){return nom;} public void setNom(String value){nom=value;}
    public String getPrenom(){return prenom;} public void setPrenom(String value){prenom=value;}
    public String getCin(){return cin;} public void setCin(String value){cin=value;}
    public String getTelephone(){return telephone;} public void setTelephone(String value){telephone=value;}
    public String getEmail(){return email;} public void setEmail(String value){email=value;}
    public String afficherResume(){return prenom+" "+nom;}
}
