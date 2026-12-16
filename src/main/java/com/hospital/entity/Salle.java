package com.hospital.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity @Table(name="salle")
public class Salle {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Column(nullable=false,unique=true,length=30) private String numero; @NotBlank @Column(nullable=false,length=50) private String type; private Integer etage; private Integer capacite; private Boolean actif=true;
 public Salle() {}
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public String getNumero() { return numero; }
 public void setNumero(String value) { this.numero=value; }
 public String getType() { return type; }
 public void setType(String value) { this.type=value; }
 public Integer getEtage() { return etage; }
 public void setEtage(Integer value) { this.etage=value; }
 public Integer getCapacite() { return capacite; }
 public void setCapacite(Integer value) { this.capacite=value; }
 public Boolean getActif() { return actif; }
 public void setActif(Boolean value) { this.actif=value; }
}
