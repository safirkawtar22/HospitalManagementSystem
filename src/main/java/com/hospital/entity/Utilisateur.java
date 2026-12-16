package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="utilisateur")
public class Utilisateur {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Column(nullable=false,unique=true,length=100) private String login; @NotBlank @Column(name="mot_de_passe_hash",nullable=false,length=255) private String motDePasseHash; @NotBlank @Column(nullable=false,length=30) private String role; private Boolean actif=true;
 @Column(length=100) private String nom;
 @Column(length=100) private String prenom;
@OneToOne @JoinColumn(name="id_medecin",unique=true) private Medecin medecin; @OneToOne @JoinColumn(name="id_infirmier",unique=true) private Infirmier infirmier;
 public Utilisateur() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public String getLogin() { return login; }
 public void setLogin(String value) { this.login=value; }
 public String getMotDePasseHash() { return motDePasseHash; }
 public void setMotDePasseHash(String value) { this.motDePasseHash=value; }
 public String getRole() { return role; }
 public void setRole(String value) { this.role=value; }
 public Boolean getActif() { return actif; }
 public void setActif(Boolean value) { this.actif=value; }
 public String getNom() { return nom; }
 public void setNom(String value) { this.nom=value; }
 public String getPrenom() { return prenom; }
 public void setPrenom(String value) { this.prenom=value; }
 public Medecin getMedecin() { return medecin; }
 public void setMedecin(Medecin value) { this.medecin=value; }
 public Infirmier getInfirmier() { return infirmier; }
 public void setInfirmier(Infirmier value) { this.infirmier=value; }
}
