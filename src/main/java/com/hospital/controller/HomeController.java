package com.hospital.controller;

import com.hospital.entity.Utilisateur;
import com.hospital.repository.InfirmierRepository;
import com.hospital.repository.MedecinRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.RendezVousRepository;
import com.hospital.repository.UtilisateurRepository;
import com.hospital.service.impl.RoleDataScope;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
public class HomeController {
    private final PatientRepository patients;
    private final MedecinRepository medecins;
    private final InfirmierRepository infirmiers;
    private final RendezVousRepository rendezVous;
    private final UtilisateurRepository utilisateurs;
    private final RoleDataScope scope;

    public HomeController(PatientRepository patients, MedecinRepository medecins, InfirmierRepository infirmiers,
                          RendezVousRepository rendezVous, UtilisateurRepository utilisateurs, RoleDataScope scope) {
        this.patients = patients;
        this.medecins = medecins;
        this.infirmiers = infirmiers;
        this.rendezVous = rendezVous;
        this.utilisateurs = utilisateurs;
        this.scope = scope;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        String role = authentication.getAuthorities().stream().map(a -> a.getAuthority()).findFirst().orElse("");
        return switch (role) {
            case "ROLE_ADMIN" -> "redirect:/dashboard/admin";
            case "ROLE_SECRETAIRE" -> "redirect:/dashboard/secretaire";
            case "ROLE_MEDECIN" -> "redirect:/dashboard/medecin";
            case "ROLE_INFIRMIER" -> "redirect:/dashboard/infirmier";
            default -> "redirect:/403";
        };
    }

    @GetMapping("/dashboard/admin")
    public String admin(Model model, Authentication authentication) {
        return dashboard(model, authentication, "ADMIN", "Votre établissement, en un regard",
                "Pilotez les accès, les équipes et l’activité de l’établissement.");
    }

    @GetMapping("/dashboard/secretaire")
    public String secretary(Model model, Authentication authentication) {
        return dashboard(model, authentication, "SECRETAIRE", "L’organisation, en toute simplicité",
                "Coordonnez l’accueil, les rendez-vous et le parcours des patients.");
    }

    @GetMapping("/dashboard/medecin")
    public String doctor(Model model, Authentication authentication) {
        return dashboard(model, authentication, "MEDECIN", "Votre pratique, au même endroit",
                "Retrouvez votre agenda et les informations utiles à votre prise en charge.");
    }

    @GetMapping("/dashboard/infirmier")
    public String nurse(Model model, Authentication authentication) {
        return dashboard(model, authentication, "INFIRMIER", "Votre équipe, votre planning",
                "Accédez à vos affectations et aux dossiers liés à vos interventions.");
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/403")
    public String forbidden() {
        return "error/403";
    }

    private String dashboard(Model model, Authentication auth, String role, String title, String description) {
        Utilisateur user = utilisateurs.findByLoginAndActifTrue(auth.getName()).orElseThrow();
        boolean admin = "ADMIN".equals(role);
        boolean secretary = "SECRETAIRE".equals(role);
        boolean doctor = "MEDECIN".equals(role);
        boolean nurse = "INFIRMIER".equals(role);
        model.addAttribute("dashboardTitle", title);
        model.addAttribute("welcomeTitle", "Bonjour" + (user.getPrenom() == null ? "" : ", " + user.getPrenom()) + "");
        model.addAttribute("welcomeDescription", description);
        model.addAttribute("roleLabel", roleLabel(role));
        model.addAttribute("overviewTitle", admin || secretary ? "L’activité de l’établissement" : "Votre activité");
        model.addAttribute("today", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)));
        model.addAttribute("isAdmin", admin);
        model.addAttribute("isSecretary", secretary);
        model.addAttribute("isDoctor", doctor);
        model.addAttribute("isNurse", nurse);
        model.addAttribute("canSeePatients", admin || secretary || doctor || nurse);
        model.addAttribute("canSeeAppointments", true);
        model.addAttribute("canSeeOperations", true);
        model.addAttribute("patients", scope.patientsFor(auth, patients.findAll()).size());
        model.addAttribute("medecins", admin || secretary ? medecins.count() : 0);
        model.addAttribute("infirmiers", admin || secretary ? infirmiers.count() : 0);
        model.addAttribute("rendezVous", scope.appointmentsFor(auth).size());
        return "dashboard";
    }

    private String roleLabel(String role) {
        return switch (role) {
            case "ADMIN" -> "Administration";
            case "SECRETAIRE" -> "Secrétariat";
            case "MEDECIN" -> "Espace médecin";
            default -> "Espace infirmier";
        };
    }
}
