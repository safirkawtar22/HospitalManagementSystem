package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class RendezVousForm {
    @NotNull private Long patientId;
    @NotNull private Long medecinId;
    @NotNull private Long salleId;
    private Long infirmierId;
    @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) private LocalDateTime dateHeure;
    @NotNull @Positive private Integer dureeMinutes;
    private String motif;
    public Long getPatientId(){return patientId;} public void setPatientId(Long v){patientId=v;}
    public Long getMedecinId(){return medecinId;} public void setMedecinId(Long v){medecinId=v;}
    public Long getSalleId(){return salleId;} public void setSalleId(Long v){salleId=v;}
    public Long getInfirmierId(){return infirmierId;} public void setInfirmierId(Long v){infirmierId=v;}
    public LocalDateTime getDateHeure(){return dateHeure;} public void setDateHeure(LocalDateTime v){dateHeure=v;}
    public Integer getDureeMinutes(){return dureeMinutes;} public void setDureeMinutes(Integer v){dureeMinutes=v;}
    public String getMotif(){return motif;} public void setMotif(String v){motif=v;}
}
