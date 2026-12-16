package com.hospital.controller;

import com.hospital.dto.InfirmierForm;
import com.hospital.entity.Infirmier;
import com.hospital.repository.SpecialiteRepository;
import com.hospital.service.interfaces.InfirmierService;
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
@RequestMapping("/infirmiers")
public class InfirmierController {
    private final InfirmierService service;
    private final SpecialiteRepository specialites;

    public InfirmierController(InfirmierService service, SpecialiteRepository specialites) {
        this.service = service;
        this.specialites = specialites;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("infirmiers", service.findAll());
        return "infirmiers/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/nouveau")
    public String create(Model model) {
        model.addAttribute("form", new InfirmierForm());
        addSpecialites(model);
        return "infirmiers/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model) {
        Infirmier infirmier = service.findById(id);
        InfirmierForm form = new InfirmierForm();
        form.setId(infirmier.getId());
        form.setNom(infirmier.getNom());
        form.setPrenom(infirmier.getPrenom());
        form.setCin(infirmier.getCin());
        form.setTelephone(infirmier.getTelephone());
        form.setEmail(infirmier.getEmail());
        form.setMatricule(infirmier.getMatricule());
        form.setSpecialiteId(infirmier.getSpecialite() == null ? null : infirmier.getSpecialite().getId());
        form.setActif(Boolean.TRUE.equals(infirmier.getActif()));
        model.addAttribute("form", form);
        addSpecialites(model);
        return "infirmiers/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/enregistrer")
    public String save(@ModelAttribute("form") InfirmierForm form, Model model, RedirectAttributes flash) {
        try {
            service.enregistrer(form);
            flash.addFlashAttribute("success", "Infirmier enregistré.");
            return "redirect:/infirmiers";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            addSpecialites(model);
            return "infirmiers/form";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/statut")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        service.changerStatut(id);
        flash.addFlashAttribute("success", "Le statut de l'infirmier a été mis à jour.");
        return "redirect:/infirmiers";
    }

    private void addSpecialites(Model model) {
        model.addAttribute("specialites", specialites.findAll());
    }
}
