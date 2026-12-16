package com.hospital.controller;

import com.hospital.dto.MedecinForm;
import com.hospital.entity.Medecin;
import com.hospital.repository.SpecialiteRepository;
import com.hospital.service.interfaces.MedecinService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/medecins")
public class MedecinController {
    private final MedecinService service;
    private final SpecialiteRepository specialites;

    public MedecinController(MedecinService service, SpecialiteRepository specialites) {
        this.service = service;
        this.specialites = specialites;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("medecins", service.findAll());
        return "medecins/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/nouveau")
    public String create(Model model) {
        model.addAttribute("form", new MedecinForm());
        addSpecialites(model);
        return "medecins/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model) {
        Medecin medecin = service.findById(id);
        MedecinForm form = new MedecinForm();
        form.setId(medecin.getId());
        form.setNom(medecin.getNom());
        form.setPrenom(medecin.getPrenom());
        form.setCin(medecin.getCin());
        form.setTelephone(medecin.getTelephone());
        form.setEmail(medecin.getEmail());
        form.setNumeroOrdre(medecin.getNumeroOrdre());
        form.setSpecialiteId(medecin.getSpecialite() == null ? null : medecin.getSpecialite().getId());
        form.setActif(Boolean.TRUE.equals(medecin.getActif()));
        model.addAttribute("form", form);
        addSpecialites(model);
        return "medecins/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/enregistrer")
    public String save(@ModelAttribute("form") MedecinForm form, Model model, RedirectAttributes flash) {
        try {
            service.enregistrer(form);
            flash.addFlashAttribute("success", "Médecin enregistré.");
            return "redirect:/medecins";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            addSpecialites(model);
            return "medecins/form";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/statut")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        service.changerStatut(id);
        flash.addFlashAttribute("success", "Le statut du médecin a été mis à jour.");
        return "redirect:/medecins";
    }

    private void addSpecialites(Model model) {
        model.addAttribute("specialites", specialites.findAll());
    }
}
