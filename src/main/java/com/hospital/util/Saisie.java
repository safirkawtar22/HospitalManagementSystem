package com.hospital.util;

import java.util.regex.Pattern;

public final class Saisie {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Saisie() {}

    public static String optionnel(String valeur, int longueurMax) {
        if (valeur == null || valeur.isBlank()) return null;
        String texte = valeur.trim();
        if (texte.length() > longueurMax) {
            throw new IllegalArgumentException("Un champ dépasse la longueur maximale de " + longueurMax + " caractères.");
        }
        return texte;
    }

    public static String obligatoire(String valeur, int longueurMax, String message) {
        String texte = optionnel(valeur, longueurMax);
        if (texte == null) throw new IllegalArgumentException(message);
        return texte;
    }

    public static String email(String valeur) {
        String email = optionnel(valeur, 150);
        if (email != null && !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("L'adresse email est invalide.");
        }
        return email;
    }
}
