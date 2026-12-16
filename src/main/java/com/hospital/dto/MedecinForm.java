package com.hospital.dto;

public class MedecinForm {
    private Long id;
    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
    private String email;
    private String numeroOrdre;
    private Long specialiteId;
    private boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { id = value; }
    public String getNom() { return nom; }
    public void setNom(String value) { nom = value; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String value) { prenom = value; }
    public String getCin() { return cin; }
    public void setCin(String value) { cin = value; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String value) { telephone = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public String getNumeroOrdre() { return numeroOrdre; }
    public void setNumeroOrdre(String value) { numeroOrdre = value; }
    public Long getSpecialiteId() { return specialiteId; }
    public void setSpecialiteId(Long value) { specialiteId = value; }
    public boolean isActif() { return actif; }
    public void setActif(boolean value) { actif = value; }
}
