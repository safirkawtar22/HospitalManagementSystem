package com.hospital.dto;

public class UtilisateurForm {
    private Long id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasse;
    private String confirmation;
    private String role = "SECRETAIRE";
    private Long medecinId;
    private Long infirmierId;
    private boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getConfirmation() { return confirmation; }
    public void setConfirmation(String confirmation) { this.confirmation = confirmation; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Long getMedecinId() { return medecinId; }
    public void setMedecinId(Long medecinId) { this.medecinId = medecinId; }
    public Long getInfirmierId() { return infirmierId; }
    public void setInfirmierId(Long infirmierId) { this.infirmierId = infirmierId; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
