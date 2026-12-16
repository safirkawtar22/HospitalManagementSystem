package com.hospital.service.impl;

import com.hospital.entity.DossierPatient;
import com.hospital.entity.Patient;
import com.hospital.repository.DossierPatientRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.interfaces.PatientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class PatientServiceImpl implements PatientService {
    private final PatientRepository repository;
    private final DossierPatientRepository dossierRepository;

    public PatientServiceImpl(PatientRepository repository, DossierPatientRepository dossierRepository) {
        this.repository=repository;
        this.dossierRepository=dossierRepository;
    }

    public List<Patient> findAll(){return repository.findAll();}
    public Patient findById(Long id){return repository.findById(id).orElseThrow(()->new java.util.NoSuchElementException("Patient introuvable: "+id));}

    @Transactional
    public Patient save(Patient value){
        boolean creation=value.getId()==null;
        Patient saved=repository.save(value);
        if(creation){
            DossierPatient dossier=new DossierPatient();
            dossier.setPatient(saved);
            dossier.setDateCreation(LocalDate.now());
            dossierRepository.save(dossier);
        }
        return saved;
    }

    /** Les patients ne sont jamais effacés afin de préserver la traçabilité médicale. */
    @Transactional
    public void delete(Long id){Patient patient=findById(id);patient.setActif(false);repository.save(patient);}

    @Transactional
    public void changerStatut(Long id){Patient patient=findById(id);patient.setActif(!Boolean.TRUE.equals(patient.getActif()));repository.save(patient);}
}
