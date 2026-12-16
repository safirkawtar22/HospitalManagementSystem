package com.hospital.service.impl;

import com.hospital.entity.Consultation;
import com.hospital.entity.LigneOrdonnance;
import com.hospital.entity.Medecin;
import com.hospital.entity.Operation;
import com.hospital.entity.Ordonnance;
import com.hospital.entity.Paiement;
import com.hospital.entity.Patient;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class DocumentPdfService {
    private static final Color TEAL = new Color(0x1A, 0x6B, 0x7E);
    private static final Color TEAL_CLAIR = new Color(0xE8, 0xF3, 0xF5);
    private static final Color GRIS_CLAIR = new Color(0xF4, 0xF6, 0xF7);
    private static final Color BORDURE = new Color(0xD5, 0xDE, 0xE3);
    private static final Color TEXTE = new Color(0x1B, 0x2A, 0x33);
    private static final Color TEXTE_DISCRET = new Color(0x5F, 0x6B, 0x76);
    private static final Color VERT = new Color(0x1E, 0x7B, 0x4F);
    private static final Color VERT_CLAIR = new Color(0xE3, 0xF4, 0xEA);
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.FRENCH);

    public byte[] facture(Paiement paiement) {
        Acte acte = acteDe(paiement);
        return generer(document -> {
            document.add(entete("FACTURE", paiement.getNumeroFacture(),
                    "Émise le " + DATE_HEURE.format(paiement.getDateEmission()), TEAL));
            document.add(espace(14));
            document.add(cartesIdentite(paiement.getPatient(), acte.medecin()));
            document.add(espace(14));
            document.add(tableauActe(acte, paiement.getMontant()));
            document.add(espace(14));
            document.add(bandeauReglement(paiement));
            document.add(pied("Facture établie par le secrétariat de l'établissement."));
        });
    }

    public byte[] recu(Paiement paiement, String numeroRecu) {
        if (!Boolean.TRUE.equals(paiement.getPaye()))
            throw new IllegalStateException("Le reçu est disponible uniquement après règlement.");
        Acte acte = acteDe(paiement);
        String facture = paiement.getNumeroFacture() != null ? paiement.getNumeroFacture() : "non émise";
        return generer(document -> {
            document.add(entete("REÇU", numeroRecu,
                    "Facture " + facture + " - réglée le " + DATE_HEURE.format(paiement.getDatePaiement()), VERT));
            document.add(espace(14));
            document.add(cartesIdentite(paiement.getPatient(), acte.medecin()));
            document.add(espace(14));
            document.add(tableauActe(acte, paiement.getMontant()));
            document.add(espace(14));
            document.add(bandeauReglement(paiement));
            document.add(pied("Reçu délivré après confirmation du règlement. Merci de votre confiance."));
        });
    }

    public byte[] ordonnance(Ordonnance ordonnance) {
        Consultation consultation = ordonnance.getConsultation();
        Medecin medecin = consultation.getMedecin();
        Patient patient = consultation.getDossier().getPatient();
        boolean validee = ordonnance.estValidee();
        return generer(document -> {
            String sousTitre = validee
                    ? "Validée le " + DATE_HEURE.format(ordonnance.getDateValidation())
                    : "BROUILLON - non validée";
            document.add(entete("ORDONNANCE", ordonnance.getNumeroOrdonnance(), sousTitre, TEAL));
            document.add(espace(14));
            document.add(cartesIdentite(patient, medecin));
            document.add(espace(10));
            document.add(paragraphe("Consultation du " + DATE_HEURE.format(consultation.getDateConsultation()),
                    9, Font.NORMAL, TEXTE_DISCRET, 10));
            document.add(tableauMedicaments(ordonnance.getLignes()));
            document.add(espace(30));
            document.add(signature(validee));
            document.add(pied("Document médical confidentiel."));
        });
    }

    @FunctionalInterface
    private interface Contenu {
        void ecrire(Document document) throws DocumentException;
    }

    private record Acte(LocalDateTime date, String libelle, Medecin medecin) {}

    private Acte acteDe(Paiement paiement) {
        if (paiement.getConsultation() != null) {
            Consultation consultation = paiement.getConsultation();
            return new Acte(consultation.getDateConsultation(), "Consultation médicale", consultation.getMedecin());
        }
        Operation operation = paiement.getOperation();
        return new Acte(operation.getDateHeure(), "Opération : " + operation.getTypeOperation(), operation.getMedecin());
    }

    private byte[] generer(Contenu contenu) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 50);
        try {
            PdfWriter.getInstance(document, sortie);
            document.open();
            contenu.ecrire(document);
            document.close();
            return sortie.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Génération du PDF impossible.", ex);
        }
    }

    private PdfPTable entete(String titre, String numero, String sousTitre, Color fond) {
        PdfPTable table = new PdfPTable(new float[]{1.1f, 1f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(4);

        PdfPCell marque = new PdfPCell();
        marque.setBackgroundColor(fond);
        marque.setBorder(Rectangle.NO_BORDER);
        marque.setPadding(18);
        marque.addElement(paragraphe("HMS", 22, Font.BOLD, Color.WHITE, 2));
        marque.addElement(paragraphe("HOSPITAL MANAGEMENT", 8, Font.NORMAL, Color.WHITE, 0));

        PdfPCell bloc = new PdfPCell();
        bloc.setBackgroundColor(fond);
        bloc.setBorder(Rectangle.NO_BORDER);
        bloc.setPadding(18);
        bloc.addElement(alignDroite(paragraphe(titre, 20, Font.BOLD, Color.WHITE, 2)));
        bloc.addElement(alignDroite(paragraphe(numero, 10, Font.NORMAL, Color.WHITE, 2)));
        bloc.addElement(alignDroite(paragraphe(sousTitre, 9, Font.NORMAL, Color.WHITE, 0)));

        table.addCell(marque);
        table.addCell(bloc);
        return table;
    }

    private PdfPTable cartesIdentite(Patient patient, Medecin medecin) {
        PdfPTable table = new PdfPTable(new float[]{1f, 1f});
        table.setWidthPercentage(100);
        table.addCell(carte("PATIENT",
                patient.getPrenom() + " " + patient.getNom(),
                "CIN : " + nz(patient.getCin()),
                "Téléphone : " + nz(patient.getTelephone())));
        table.addCell(carte("MÉDECIN",
                "Dr " + medecin.getPrenom() + " " + medecin.getNom(),
                "Spécialité : " + libelleSpecialite(medecin),
                "N° d'ordre : " + nz(medecin.getNumeroOrdre())));
        return table;
    }

    private PdfPCell carte(String titre, String... lignes) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(GRIS_CLAIR);
        cell.setBorderColor(BORDURE);
        cell.setPadding(12);
        cell.addElement(paragraphe(titre, 8, Font.BOLD, TEAL, 4));
        for (String ligne : lignes) cell.addElement(paragraphe(ligne, 10, Font.NORMAL, TEXTE, 2));
        return cell;
    }

    private PdfPTable tableauActe(Acte acte, BigDecimal montant) {
        PdfPTable table = new PdfPTable(new float[]{1.6f, 4f, 1.6f});
        table.setWidthPercentage(100);
        table.addCell(cellule("DATE", 9, Font.BOLD, Color.WHITE, TEAL, Element.ALIGN_LEFT));
        table.addCell(cellule("ACTE", 9, Font.BOLD, Color.WHITE, TEAL, Element.ALIGN_LEFT));
        table.addCell(cellule("MONTANT", 9, Font.BOLD, Color.WHITE, TEAL, Element.ALIGN_RIGHT));
        table.addCell(cellule(DATE_HEURE.format(acte.date()), 10, Font.NORMAL, TEXTE, Color.WHITE, Element.ALIGN_LEFT));
        table.addCell(cellule(acte.libelle(), 10, Font.NORMAL, TEXTE, Color.WHITE, Element.ALIGN_LEFT));
        table.addCell(cellule(montant(montant), 10, Font.NORMAL, TEXTE, Color.WHITE, Element.ALIGN_RIGHT));
        PdfPCell libelleTotal = cellule("Total à régler", 10, Font.BOLD, TEXTE, TEAL_CLAIR, Element.ALIGN_RIGHT);
        libelleTotal.setColspan(2);
        table.addCell(libelleTotal);
        table.addCell(cellule(montant(montant), 11, Font.BOLD, TEAL, TEAL_CLAIR, Element.ALIGN_RIGHT));
        return table;
    }

    private PdfPTable tableauMedicaments(List<LigneOrdonnance> lignes) {
        PdfPTable table = new PdfPTable(new float[]{0.5f, 2.4f, 2.6f, 1.3f, 3.2f});
        table.setWidthPercentage(100);
        for (String entete : List.of("N°", "MÉDICAMENT", "POSOLOGIE", "DURÉE", "INSTRUCTIONS")) {
            table.addCell(cellule(entete, 8, Font.BOLD, Color.WHITE, TEAL, Element.ALIGN_LEFT));
        }
        if (lignes.isEmpty()) {
            PdfPCell vide = cellule("Aucun médicament enregistré.", 10, Font.NORMAL, TEXTE_DISCRET, GRIS_CLAIR, Element.ALIGN_CENTER);
            vide.setColspan(5);
            table.addCell(vide);
            return table;
        }
        int numero = 1;
        for (LigneOrdonnance ligne : lignes) {
            Color fond = numero % 2 == 0 ? GRIS_CLAIR : Color.WHITE;
            table.addCell(cellule(String.valueOf(numero), 10, Font.NORMAL, TEXTE, fond, Element.ALIGN_LEFT));
            table.addCell(cellule(ligne.getNomMedicament(), 10, Font.BOLD, TEXTE, fond, Element.ALIGN_LEFT));
            table.addCell(cellule(nz(ligne.getPosologie()), 10, Font.NORMAL, TEXTE, fond, Element.ALIGN_LEFT));
            table.addCell(cellule(nz(ligne.getDuree()), 10, Font.NORMAL, TEXTE, fond, Element.ALIGN_LEFT));
            table.addCell(cellule(nz(ligne.getInstructions()), 9, Font.NORMAL, TEXTE_DISCRET, fond, Element.ALIGN_LEFT));
            numero++;
        }
        return table;
    }

    private PdfPTable bandeauReglement(Paiement paiement) {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        if (Boolean.TRUE.equals(paiement.getPaye())) {
            table.addCell(cellule("RÈGLEMENT CONFIRMÉ le " + DATE_HEURE.format(paiement.getDatePaiement())
                    + " - mode : " + paiement.getModePaiement(), 10, Font.BOLD, VERT, VERT_CLAIR, Element.ALIGN_CENTER));
        } else {
            table.addCell(cellule("Facture en attente de règlement", 10, Font.BOLD, TEXTE_DISCRET, GRIS_CLAIR, Element.ALIGN_CENTER));
        }
        return table;
    }

    private PdfPTable signature(boolean validee) {
        PdfPTable table = new PdfPTable(new float[]{1f, 1f});
        table.setWidthPercentage(100);
        PdfPCell gauche = new PdfPCell();
        gauche.setBorder(Rectangle.NO_BORDER);
        gauche.addElement(paragraphe(validee ? "Ordonnance validée." : "Document non validé : ne pas remettre au patient.",
                9, Font.NORMAL, TEXTE_DISCRET, 0));
        PdfPCell droite = new PdfPCell();
        droite.setBorder(Rectangle.NO_BORDER);
        Paragraph cachet = paragraphe("Signature et cachet du médecin", 9, Font.BOLD, TEXTE, 0);
        cachet.setAlignment(Element.ALIGN_CENTER);
        droite.addElement(cachet);
        table.addCell(gauche);
        table.addCell(droite);
        return table;
    }

    private PdfPCell cellule(String texte, float taille, int style, Color couleur, Color fond, int alignement) {
        PdfPCell cell = new PdfPCell(new Paragraph(texte, police(taille, style, couleur)));
        cell.setBackgroundColor(fond);
        cell.setBorderColor(BORDURE);
        cell.setPadding(8);
        cell.setHorizontalAlignment(alignement);
        return cell;
    }

    private Paragraph paragraphe(String texte, float taille, int style, Color couleur, float espaceApres) {
        Paragraph paragraphe = new Paragraph(texte, police(taille, style, couleur));
        paragraphe.setSpacingAfter(espaceApres);
        return paragraphe;
    }

    private Paragraph alignDroite(Paragraph paragraphe) {
        paragraphe.setAlignment(Element.ALIGN_RIGHT);
        return paragraphe;
    }

    private Paragraph pied(String texte) {
        Paragraph paragraphe = paragraphe(texte, 8, Font.NORMAL, TEXTE_DISCRET, 0);
        paragraphe.setAlignment(Element.ALIGN_CENTER);
        paragraphe.setSpacingBefore(24);
        return paragraphe;
    }

    private Paragraph espace(float hauteur) {
        return paragraphe(" ", 4, Font.NORMAL, TEXTE, hauteur);
    }

    private Font police(float taille, int style, Color couleur) {
        return new Font(Font.HELVETICA, taille, style, couleur);
    }

    private String montant(BigDecimal valeur) {
        if (valeur == null) return "-";
        return String.format(Locale.US, "%,.2f", valeur).replace(',', ' ').replace('.', ',') + " DH";
    }

    private String libelleSpecialite(Medecin medecin) {
        return medecin.getSpecialite() == null ? "non définie" : medecin.getSpecialite().getLibelle();
    }

    private String nz(String valeur) {
        return valeur == null || valeur.isBlank() ? "-" : valeur;
    }
}
