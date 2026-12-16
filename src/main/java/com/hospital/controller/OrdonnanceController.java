package com.hospital.controller;

import com.hospital.entity.Consultation;
import com.hospital.entity.LigneOrdonnance;
import com.hospital.entity.Ordonnance;
import com.hospital.service.impl.DocumentPdfService;
import com.hospital.service.impl.OrdonnanceService;
import com.hospital.service.impl.RoleDataScope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Controller
@RequestMapping("/ordonnances")
@PreAuthorize("hasRole('MEDECIN')")
public class OrdonnanceController {
    private static final int LIGNES_AFFICHEES = 8;

    private final OrdonnanceService ordonnances;
    private final RoleDataScope scope;
    private final DocumentPdfService pdf;

    public OrdonnanceController(OrdonnanceService ordonnances, RoleDataScope scope, DocumentPdfService pdf) {
        this.ordonnances = ordonnances;
        this.scope = scope;
        this.pdf = pdf;
    }

    @GetMapping
    public String historique(Authentication authentication, Model model) {
        Long medecinId = scope.currentMedecinId(authentication);
        model.addAttribute("ordonnances", ordonnances.historique(medecinId));
        model.addAttribute("consultationsSansOrdonnance", ordonnances.consultationsSansOrdonnance(medecinId));
        return "ordonnances/list";
    }

    @GetMapping("/consultations/{consultationId}")
    public String nouvelle(@PathVariable Long consultationId, Authentication authentication, Model model) {
        Long medecinId = scope.currentMedecinId(authentication);
        Optional<Ordonnance> existante = ordonnances.ordonnanceDeConsultation(consultationId, medecinId);
        if (existante.isPresent()) return "redirect:/ordonnances/" + existante.get().getId();
        Consultation consultation = ordonnances.consultationDuMedecin(consultationId, medecinId);
        model.addAttribute("consultation", consultation);
        model.addAttribute("lignes", lignesAffichees(List.of()));
        model.addAttribute("editable", true);
        return "ordonnances/form";
    }

    @PostMapping("/consultations/{consultationId}")
    public String creer(@PathVariable Long consultationId,
            @RequestParam(name = "nomMedicament", required = false) List<String> noms,
            @RequestParam(name = "posologie", required = false) List<String> posologies,
            @RequestParam(name = "duree", required = false) List<String> durees,
            @RequestParam(name = "instructions", required = false) List<String> instructions,
            @RequestParam(defaultValue = "brouillon") String action,
            Authentication authentication, RedirectAttributes flash) {
        Long medecinId = scope.currentMedecinId(authentication);
        try {
            List<LigneOrdonnance> lignes = ordonnances.lignesDepuisFormulaire(noms, posologies, durees, instructions);
            Ordonnance ordonnance = ordonnances.creer(consultationId, medecinId, lignes, "valider".equals(action));
            flash.addFlashAttribute("success", libelleSucces(ordonnance));
            return "redirect:/ordonnances/" + ordonnance.getId();
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/ordonnances/consultations/" + consultationId;
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        Long medecinId = scope.currentMedecinId(authentication);
        Ordonnance ordonnance = ordonnances.ordonnanceDuMedecin(id, medecinId);
        model.addAttribute("ordonnance", ordonnance);
        model.addAttribute("consultation", ordonnance.getConsultation());
        model.addAttribute("lignes", lignesAffichees(ordonnance.getLignes()));
        model.addAttribute("editable", !ordonnance.estValidee());
        return "ordonnances/form";
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
            @RequestParam(name = "nomMedicament", required = false) List<String> noms,
            @RequestParam(name = "posologie", required = false) List<String> posologies,
            @RequestParam(name = "duree", required = false) List<String> durees,
            @RequestParam(name = "instructions", required = false) List<String> instructions,
            @RequestParam(defaultValue = "brouillon") String action,
            Authentication authentication, RedirectAttributes flash) {
        Long medecinId = scope.currentMedecinId(authentication);
        try {
            List<LigneOrdonnance> lignes = ordonnances.lignesDepuisFormulaire(noms, posologies, durees, instructions);
            Ordonnance ordonnance = ordonnances.enregistrerBrouillon(id, medecinId, lignes, "valider".equals(action));
            flash.addFlashAttribute("success", libelleSucces(ordonnance));
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ordonnances/" + id;
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id, Authentication authentication) {
        Long medecinId = scope.currentMedecinId(authentication);
        Ordonnance ordonnance = ordonnances.ordonnanceDuMedecin(id, medecinId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + ordonnance.getNumeroOrdonnance() + ".pdf\"")
                .body(pdf.ordonnance(ordonnance));
    }

    private List<LigneOrdonnance> lignesAffichees(List<LigneOrdonnance> existantes) {
        List<LigneOrdonnance> lignes = new ArrayList<>(existantes);
        while (lignes.size() < LIGNES_AFFICHEES) lignes.add(new LigneOrdonnance());
        return lignes;
    }

    private String libelleSucces(Ordonnance ordonnance) {
        return "Ordonnance " + ordonnance.getNumeroOrdonnance()
                + (ordonnance.estValidee() ? " validée. Elle ne peut plus être modifiée." : " enregistrée en brouillon.");
    }
}
