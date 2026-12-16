package com.hospital.controller;

import com.hospital.dto.OperationForm;
import com.hospital.dto.RendezVousForm;
import com.hospital.entity.*;
import com.hospital.repository.*;
import com.hospital.service.impl.GestionPlanningService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class WorkflowController {
    private final GestionPlanningService workflow;
    private final PatientRepository patients;
    private final MedecinRepository medecins;
    private final SalleRepository salles;
    private final InfirmierRepository infirmiers;
    private final ConsultationRepository consultations;
    private final RendezVousRepository rendezVous;
    private final OperationRepository operations;
    private final SpecialiteRepository specialites;
    private final com.hospital.service.impl.RoleDataScope scope;

    public WorkflowController(GestionPlanningService workflow, PatientRepository patients, MedecinRepository medecins,
            SalleRepository salles, InfirmierRepository infirmiers, ConsultationRepository consultations,
            RendezVousRepository rendezVous, OperationRepository operations,
            SpecialiteRepository specialites, com.hospital.service.impl.RoleDataScope scope) {
        this.workflow=workflow; this.patients=patients; this.medecins=medecins; this.salles=salles;
        this.infirmiers=infirmiers; this.consultations=consultations; this.rendezVous=rendezVous;
        this.operations=operations; this.specialites=specialites; this.scope=scope;
    }

    @GetMapping("/rendez-vous")
    public String listeRendezVous(Model model, org.springframework.security.core.Authentication authentication) { model.addAttribute("items",scope.appointmentsFor(authentication)); return "workflows/rendez-vous"; }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @GetMapping("/rendez-vous/nouveau")
    public String nouveauRendezVous(Model model) {
        model.addAttribute("form",new RendezVousForm());
        model.addAttribute("patients",patients.findAll()); model.addAttribute("medecins",medecins.findAll());
        model.addAttribute("salles",salles.findAll()); model.addAttribute("infirmiers",infirmiers.findAll());
        return "workflows/rendez-vous-form";
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @PostMapping("/rendez-vous")
    public String creerRendezVous(@Valid @ModelAttribute("form") RendezVousForm form, BindingResult errors,
                                  Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) { chargerListesRdv(model); return "workflows/rendez-vous-form"; }
        try {
            RendezVous rdv=new RendezVous(); rdv.setPatient(patients.getReferenceById(form.getPatientId()));
            rdv.setMedecin(medecins.getReferenceById(form.getMedecinId())); rdv.setSalle(salles.getReferenceById(form.getSalleId()));
            if(form.getInfirmierId()!=null) rdv.setInfirmier(infirmiers.getReferenceById(form.getInfirmierId()));
            rdv.setDateHeure(form.getDateHeure()); rdv.setDureeMinutes(form.getDureeMinutes()); rdv.setMotif(form.getMotif());
            workflow.planifierRendezVous(rdv); flash.addFlashAttribute("success","Rendez-vous planifié.");
            return "redirect:/rendez-vous";
        } catch (RuntimeException ex) { model.addAttribute("workflowError",ex.getMessage()); chargerListesRdv(model); return "workflows/rendez-vous-form"; }
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @GetMapping("/rendez-vous/{id}/modifier")
    public String modifierRendezVous(@PathVariable Long id,Model model){
        RendezVous r=rendezVous.findById(id).orElseThrow();
        if(!"PLANIFIE".equalsIgnoreCase(r.getStatut())) throw new IllegalStateException("Seul un rendez-vous planifié peut être modifié.");
        RendezVousForm f=new RendezVousForm();f.setPatientId(r.getPatient().getId());f.setMedecinId(r.getMedecin().getId());
        f.setSalleId(r.getSalle().getId());f.setInfirmierId(r.getInfirmier()==null?null:r.getInfirmier().getId());
        f.setDateHeure(r.getDateHeure());f.setDureeMinutes(r.getDureeMinutes());f.setMotif(r.getMotif());
        model.addAttribute("form",f);model.addAttribute("editingId",id);chargerListesRdv(model);return "workflows/rendez-vous-form";
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @PostMapping("/rendez-vous/{id}")
    public String enregistrerModification(@PathVariable Long id,@Valid @ModelAttribute("form") RendezVousForm form,
            BindingResult errors,Model model,RedirectAttributes flash){
        if(errors.hasErrors()){model.addAttribute("editingId",id);chargerListesRdv(model);return "workflows/rendez-vous-form";}
        try{RendezVous r=rendezVous.findById(id).orElseThrow();if(!"PLANIFIE".equalsIgnoreCase(r.getStatut()))throw new IllegalStateException("Seul un rendez-vous planifié peut être modifié.");
            r.setPatient(patients.getReferenceById(form.getPatientId()));r.setMedecin(medecins.getReferenceById(form.getMedecinId()));r.setSalle(salles.getReferenceById(form.getSalleId()));
            r.setInfirmier(form.getInfirmierId()==null?null:infirmiers.getReferenceById(form.getInfirmierId()));r.setDateHeure(form.getDateHeure());r.setDureeMinutes(form.getDureeMinutes());r.setMotif(form.getMotif());
            workflow.planifierRendezVous(r);flash.addFlashAttribute("success","Rendez-vous modifié.");return "redirect:/rendez-vous";
        }catch(RuntimeException ex){model.addAttribute("editingId",id);model.addAttribute("workflowError",ex.getMessage());chargerListesRdv(model);return "workflows/rendez-vous-form";}
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE','MEDECIN')")
    @PostMapping("/rendez-vous/{id}/confirmer")
    public String confirmer(@PathVariable Long id, org.springframework.security.core.Authentication authentication, RedirectAttributes flash) {
        try {
            scope.requireAppointmentAccess(authentication, id);
            workflow.confirmerRendezVous(id);
            flash.addFlashAttribute("success", "Rendez-vous confirmé.");
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/rendez-vous";
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @PostMapping("/rendez-vous/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes flash) {
        try { workflow.annulerRendezVous(id); flash.addFlashAttribute("success","Rendez-vous annulé."); }
        catch(RuntimeException ex){flash.addFlashAttribute("error",ex.getMessage());} return "redirect:/rendez-vous";
    }

    @GetMapping("/operations")
    public String listeOperations(Model model,org.springframework.security.core.Authentication authentication){model.addAttribute("items",scope.operationsFor(authentication));return "workflows/operations";}
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @GetMapping("/operations/nouveau")
    public String nouvelleOperation(Model model){
        model.addAttribute("form",new OperationForm());model.addAttribute("patients",patients.findAll());
        model.addAttribute("medecins",medecins.findAll());model.addAttribute("salles",salles.findAll());
        model.addAttribute("infirmiers",infirmiers.findAll());model.addAttribute("consultations",consultations.findAll());
        model.addAttribute("specialites",specialites.findAll());return "workflows/operation-form";
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @PostMapping("/operations")
    public String creerOperation(@Valid @ModelAttribute("form") OperationForm form,BindingResult errors,Model model,RedirectAttributes flash){
        if(errors.hasErrors()){chargerListesOperation(model);return "workflows/operation-form";}
        try{
            Operation op=new Operation();op.setPatient(patients.getReferenceById(form.getPatientId()));op.setMedecin(medecins.getReferenceById(form.getMedecinId()));
            op.setSalle(salles.getReferenceById(form.getSalleId()));if(form.getConsultationId()!=null)op.setConsultation(consultations.getReferenceById(form.getConsultationId()));
            op.setTypeOperation(form.getTypeOperation());op.setDateHeure(form.getDateHeure());op.setDureeMinutes(form.getDureeMinutes());
            workflow.planifierOperation(op,form.getInfirmierIds());flash.addFlashAttribute("success","Opération planifiée et équipe affectée.");return "redirect:/operations";
        }catch(RuntimeException ex){model.addAttribute("workflowError",ex.getMessage());chargerListesOperation(model);return "workflows/operation-form";}
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','MEDECIN')")
    @PostMapping("/operations/{id}/demarrer")
    public String demarrerOperation(@PathVariable Long id,org.springframework.security.core.Authentication authentication,RedirectAttributes flash){
        try{scope.requireOperationAccess(authentication,id);workflow.demarrerOperation(id);flash.addFlashAttribute("success","Opération démarrée.");}
        catch(RuntimeException ex){flash.addFlashAttribute("error",ex.getMessage());}return "redirect:/operations";
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE')")
    @PostMapping("/operations/{id}/annuler")
    public String annulerOperation(@PathVariable Long id,RedirectAttributes flash){
        try{workflow.annulerOperation(id);flash.addFlashAttribute("success","Opération annulée.");}
        catch(RuntimeException ex){flash.addFlashAttribute("error",ex.getMessage());}return "redirect:/operations";
    }
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','MEDECIN')")
    @PostMapping("/operations/{id}/terminer")
    public String terminerOperation(@PathVariable Long id,@RequestParam String compteRendu,org.springframework.security.core.Authentication authentication,RedirectAttributes flash){
        try{scope.requireOperationAccess(authentication,id);workflow.terminerOperation(id,compteRendu);flash.addFlashAttribute("success","Opération terminée. Générez sa facture depuis Paiements.");}
        catch(RuntimeException ex){flash.addFlashAttribute("error",ex.getMessage());}return "redirect:/operations";
    }

    @GetMapping("/consultations")
    public String listeConsultations(Model model,org.springframework.security.core.Authentication authentication){var visibleAppointments=scope.appointmentsFor(authentication);model.addAttribute("items",scope.consultationsFor(authentication,consultations.findAll()));model.addAttribute("rendezVousConfirmes",visibleAppointments.stream().filter(r->"CONFIRME".equalsIgnoreCase(r.getStatut())).toList());return "workflows/consultations";}
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','MEDECIN')")
    @PostMapping("/consultations")
    public String consultation(@RequestParam Long rendezVousId,@RequestParam(required=false) String diagnostic,
            @RequestParam(required=false) String prescription,@RequestParam(required=false) String observations,org.springframework.security.core.Authentication authentication,RedirectAttributes flash){
        try{scope.requireAppointmentAccess(authentication,rendezVousId);Consultation c=new Consultation();RendezVous rdv=rendezVous.findById(rendezVousId).orElseThrow();c.setRendezVous(rdv);c.setDateConsultation(LocalDateTime.now());c.setDiagnostic(diagnostic);c.setPrescription(prescription);c.setObservations(observations);workflow.enregistrerConsultation(c);flash.addFlashAttribute("success","Consultation enregistrée. Générez sa facture depuis Paiements.");}
        catch(RuntimeException ex){flash.addFlashAttribute("error",ex.getMessage());}return "redirect:/consultations";
    }


    private void chargerListesRdv(Model model){model.addAttribute("patients",patients.findAll());model.addAttribute("medecins",medecins.findAll());model.addAttribute("salles",salles.findAll());model.addAttribute("infirmiers",infirmiers.findAll());}
    private void chargerListesOperation(Model model){model.addAttribute("patients",patients.findAll());model.addAttribute("medecins",medecins.findAll());model.addAttribute("salles",salles.findAll());model.addAttribute("infirmiers",infirmiers.findAll());model.addAttribute("consultations",consultations.findAll());model.addAttribute("specialites",specialites.findAll());}
}
