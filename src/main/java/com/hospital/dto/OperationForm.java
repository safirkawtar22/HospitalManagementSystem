package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.ArrayList;
import java.util.List;

public class OperationForm {
    @NotNull private Long patientId;
    @NotNull private Long medecinId;
    @NotNull private Long salleId;
    private Long consultationId;
    @NotBlank private String typeOperation;
    @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) private LocalDateTime dateHeure;
    @NotNull @Positive private Integer dureeMinutes;
    @NotNull private List<Long> infirmierIds = new ArrayList<>();
    public Long getPatientId(){return patientId;} public void setPatientId(Long v){patientId=v;}
    public Long getMedecinId(){return medecinId;} public void setMedecinId(Long v){medecinId=v;}
    public Long getSalleId(){return salleId;} public void setSalleId(Long v){salleId=v;}
    public Long getConsultationId(){return consultationId;} public void setConsultationId(Long v){consultationId=v;}
    public String getTypeOperation(){return typeOperation;} public void setTypeOperation(String v){typeOperation=v;}
    public LocalDateTime getDateHeure(){return dateHeure;} public void setDateHeure(LocalDateTime v){dateHeure=v;}
    public Integer getDureeMinutes(){return dureeMinutes;} public void setDureeMinutes(Integer v){dureeMinutes=v;}
    public List<Long> getInfirmierIds(){return infirmierIds;} public void setInfirmierIds(List<Long> v){infirmierIds=v;}
}
