package com.hospital.controller;

import com.hospital.entity.Paiement;
import com.hospital.service.impl.DocumentPdfService;
import com.hospital.service.impl.FacturationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;

@Controller
public class FacturationController {
    private static final List<String> ONGLETS = List.of("paiements", "factures", "recus");

    private final FacturationService facturation;
    private final DocumentPdfService pdf;

    public FacturationController(FacturationService facturation, DocumentPdfService pdf) {
        this.facturation = facturation;
        this.pdf = pdf;
    }

    @GetMapping("/paiements")
    public String liste(@RequestParam(defaultValue = "paiements") String onglet, Model model) {
        model.addAttribute("onglet", ONGLETS.contains(onglet) ? onglet : "paiements");
        model.addAttribute("items", facturation.lignesPaiement());
        model.addAttribute("recus", facturation.recus());
        return "workflows/paiements";
    }

    @PostMapping("/paiements/{id}/regler")
    public String regler(@PathVariable Long id, @RequestParam BigDecimal montant,
            @RequestParam String modePaiement, RedirectAttributes flash) {
        try {
            facturation.reglerPaiement(id, montant, modePaiement);
            flash.addFlashAttribute("success", "Paiement enregistré. Le reçu PDF est disponible dans l'onglet Reçus.");
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/paiements?onglet=paiements";
    }

    @PostMapping("/paiements/{id}/emettre")
    public String emettre(@PathVariable Long id, @RequestParam BigDecimal montant, RedirectAttributes flash) {
        try {
            Paiement facture = facturation.emettreFacture(id, montant);
            flash.addFlashAttribute("success", "Facture " + facture.getNumeroFacture() + " émise.");
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/paiements?onglet=factures";
    }

    @GetMapping("/paiements/{id}/facture.pdf")
    public ResponseEntity<byte[]> facturePdf(@PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean telecharger) {
        Paiement paiement = facturation.trouverPaiement(id);
        if (paiement.getNumeroFacture() == null) {
            return indisponible("La facture doit être émise avant d'être imprimée.");
        }
        return pdfResponse(pdf.facture(paiement), paiement.getNumeroFacture(), telecharger);
    }

    @GetMapping("/paiements/{id}/recu.pdf")
    public ResponseEntity<byte[]> recuPdf(@PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean telecharger) {
        Paiement paiement = facturation.trouverPaiement(id);
        if (!Boolean.TRUE.equals(paiement.getPaye())) {
            return indisponible("Le reçu est disponible uniquement après confirmation du règlement.");
        }
        String numeroRecu = facturation.numeroRecu(paiement);
        return pdfResponse(pdf.recu(paiement, numeroRecu), numeroRecu, telecharger);
    }

    private ResponseEntity<byte[]> indisponible(String message) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.TEXT_PLAIN)
                .body(message.getBytes(StandardCharsets.UTF_8));
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] contenu, String nomFichier, boolean telecharger) {
        String affichage = telecharger ? "attachment" : "inline";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, affichage + "; filename=\"" + nomFichier + ".pdf\"")
                .body(contenu);
    }
}
