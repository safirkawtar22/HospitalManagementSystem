package com.hospital.controller;

import com.hospital.dto.SalleForm;
import com.hospital.entity.Salle;
import com.hospital.service.interfaces.SalleService;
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
@RequestMapping("/salles")
public class SalleController {
    private final SalleService service;

    public SalleController(SalleService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("salles", service.findAll());
        return "salles/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/nouveau")
    public String create(Model model) {
        model.addAttribute("form", new SalleForm());
        return "salles/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model) {
        Salle salle = service.findById(id);
        SalleForm form = new SalleForm();
        form.setId(salle.getId());
        form.setNumero(salle.getNumero());
        form.setType(salle.getType());
        form.setEtage(salle.getEtage());
        form.setCapacite(salle.getCapacite());
        form.setActif(Boolean.TRUE.equals(salle.getActif()));
        model.addAttribute("form", form);
        return "salles/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/enregistrer")
    public String save(@ModelAttribute("form") SalleForm form, Model model, RedirectAttributes flash) {
        try {
            service.enregistrer(form);
            flash.addFlashAttribute("success", "Salle enregistrée.");
            return "redirect:/salles";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "salles/form";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/statut")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        service.changerStatut(id);
        flash.addFlashAttribute("success", "Le statut de la salle a été mis à jour.");
        return "redirect:/salles";
    }
}
