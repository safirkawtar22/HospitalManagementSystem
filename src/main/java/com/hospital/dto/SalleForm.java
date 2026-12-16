package com.hospital.dto;

public class SalleForm {
    private Long id;
    private String numero;
    private String type;
    private Integer etage;
    private Integer capacite;
    private boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { id = value; }
    public String getNumero() { return numero; }
    public void setNumero(String value) { numero = value; }
    public String getType() { return type; }
    public void setType(String value) { type = value; }
    public Integer getEtage() { return etage; }
    public void setEtage(Integer value) { etage = value; }
    public Integer getCapacite() { return capacite; }
    public void setCapacite(Integer value) { capacite = value; }
    public boolean isActif() { return actif; }
    public void setActif(boolean value) { actif = value; }
}
