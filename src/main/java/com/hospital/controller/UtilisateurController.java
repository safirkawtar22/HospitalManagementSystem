package com.hospital.controller;

import com.hospital.dto.UtilisateurForm;
import com.hospital.entity.Utilisateur;
import com.hospital.repository.InfirmierRepository;
import com.hospital.repository.MedecinRepository;
import com.hospital.repository.UtilisateurRepository;
import com.hospital.service.impl.GestionUtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/utilisateurs")
public class UtilisateurController {
    private final UtilisateurRepository users;
    private final MedecinRepository doctors;
    private final InfirmierRepository nurses;
    private final GestionUtilisateurService service;

    public UtilisateurController(UtilisateurRepository users, MedecinRepository doctors,
                                 InfirmierRepository nurses, GestionUtilisateurService service) {
        this.users = users;
        this.doctors = doctors;
        this.nurses = nurses;
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", users.findAll());
        return "utilisateurs/list";
    }

    @GetMapping("/nouveau")
    public String create(Model model) {
        model.addAttribute("form", new UtilisateurForm());
        addProfiles(model);
        return "utilisateurs/form";
    }

    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model) {
        Utilisateur user = users.findById(id).orElseThrow();
        UtilisateurForm form = new UtilisateurForm();
        form.setId(user.getId());
        form.setNom(user.getNom());
        form.setPrenom(user.getPrenom());
        form.setLogin(user.getLogin());
        form.setRole(user.getRole().replace("ROLE_", ""));
        form.setActif(Boolean.TRUE.equals(user.getActif()));
        if (user.getMedecin() != null) form.setMedecinId(user.getMedecin().getId());
        if (user.getInfirmier() != null) form.setInfirmierId(user.getInfirmier().getId());
        model.addAttribute("form", form);
        addProfiles(model);
        return "utilisateurs/form";
    }

    @PostMapping("/enregistrer")
    public String save(UtilisateurForm form, Model model, RedirectAttributes flash) {
        try {
            service.save(form);
            flash.addFlashAttribute("success", "Compte utilisateur enregistré.");
            return "redirect:/utilisateurs";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("form", form);
            model.addAttribute("error", ex.getMessage());
            addProfiles(model);
            return "utilisateurs/form";
        }
    }

    @PostMapping("/{id}/statut")
    public String toggle(@PathVariable Long id, org.springframework.security.core.Authentication authentication, RedirectAttributes flash) {
        try {
            service.toggleActive(id, authentication.getName());
            flash.addFlashAttribute("success", "Le statut du compte a été mis à jour.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/utilisateurs";
    }

    private void addProfiles(Model model) {
        model.addAttribute("medecins", doctors.findAll().stream().filter(d -> Boolean.TRUE.equals(d.getActif())).toList());
        model.addAttribute("infirmiers", nurses.findAll().stream().filter(i -> Boolean.TRUE.equals(i.getActif())).toList());
    }
}
