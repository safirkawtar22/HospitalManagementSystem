package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="specialite")
public class Specialite {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true, length=100) private String libelle;
 public Specialite() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public String getLibelle() { return libelle; }
 public void setLibelle(String value) { this.libelle=value; }
}
