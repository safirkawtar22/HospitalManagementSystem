package com.hospital.service.impl;

import com.hospital.dto.UtilisateurForm;
import com.hospital.entity.Infirmier;
import com.hospital.entity.Medecin;
import com.hospital.entity.Utilisateur;
import com.hospital.repository.InfirmierRepository;
import com.hospital.repository.MedecinRepository;
import com.hospital.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class GestionUtilisateurService {
    private static final Set<String> ROLES = Set.of("ADMIN", "SECRETAIRE", "MEDECIN", "INFIRMIER");
    private final UtilisateurRepository users;
    private final MedecinRepository doctors;
    private final InfirmierRepository nurses;
    private final PasswordEncoder encoder;

    public GestionUtilisateurService(UtilisateurRepository users, MedecinRepository doctors,
                                     InfirmierRepository nurses, PasswordEncoder encoder) {
        this.users = users;
        this.doctors = doctors;
        this.nurses = nurses;
        this.encoder = encoder;
    }

    @Transactional
    public Utilisateur save(UtilisateurForm form) {
        String role = form.getRole() == null ? "" : form.getRole().trim().toUpperCase(Locale.ROOT);
        String login = form.getLogin() == null ? "" : form.getLogin().trim();
        String password = form.getMotDePasse() == null ? "" : form.getMotDePasse();
        String confirmation = form.getConfirmation() == null ? "" : form.getConfirmation();
        if (!ROLES.contains(role)) throw new IllegalArgumentException("Le rôle sélectionné est invalide.");
        if (login.isBlank() || login.length() > 100) throw new IllegalArgumentException("Le login est obligatoire (100 caractères maximum).");
        if (form.getNom() == null || form.getNom().isBlank() || form.getPrenom() == null || form.getPrenom().isBlank())
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        if (users.findAll().stream().anyMatch(u -> u.getLogin().equalsIgnoreCase(login) && !u.getId().equals(form.getId())))
            throw new IllegalArgumentException("Ce login est déjà utilisé.");

        boolean creating = form.getId() == null;
        if (creating && password.isBlank()) throw new IllegalArgumentException("Le mot de passe initial est obligatoire.");
        if (!password.isBlank() && (password.length() < 12 || !password.equals(confirmation)))
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 12 caractères et correspondre à sa confirmation.");
        if (password.isBlank() && !confirmation.isBlank()) throw new IllegalArgumentException("Confirmez le nouveau mot de passe ou laissez les deux champs vides.");

        Utilisateur user = creating ? new Utilisateur() : users.findById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));
        user.setLogin(login);
        user.setNom(form.getNom().trim());
        user.setPrenom(form.getPrenom().trim());
        user.setRole(role);
        user.setActif(form.isActif());
        if (!password.isBlank()) user.setMotDePasseHash(encoder.encode(password));

        user.setMedecin(null);
        user.setInfirmier(null);
        if ("MEDECIN".equals(role)) {
            if (form.getMedecinId() == null || form.getInfirmierId() != null)
                throw new IllegalArgumentException("Sélectionnez une fiche médecin et uniquement celle-ci.");
            Medecin doctor = doctors.findById(form.getMedecinId()).orElseThrow(() -> new IllegalArgumentException("Fiche médecin introuvable."));
            if (!Boolean.TRUE.equals(doctor.getActif())) throw new IllegalArgumentException("La fiche médecin sélectionnée est inactive.");
            if (users.existsByMedecin_IdAndIdNot(doctor.getId(), user.getId() == null ? -1L : user.getId()))
                throw new IllegalArgumentException("Cette fiche médecin est déjà associée à un compte.");
            user.setMedecin(doctor);
        } else if ("INFIRMIER".equals(role)) {
            if (form.getInfirmierId() == null || form.getMedecinId() != null)
                throw new IllegalArgumentException("Sélectionnez une fiche infirmier et uniquement celle-ci.");
            Infirmier nurse = nurses.findById(form.getInfirmierId()).orElseThrow(() -> new IllegalArgumentException("Fiche infirmier introuvable."));
            if (!Boolean.TRUE.equals(nurse.getActif())) throw new IllegalArgumentException("La fiche infirmier sélectionnée est inactive.");
            if (users.existsByInfirmier_IdAndIdNot(nurse.getId(), user.getId() == null ? -1L : user.getId()))
                throw new IllegalArgumentException("Cette fiche infirmier est déjà associée à un compte.");
            user.setInfirmier(nurse);
        } else if (form.getMedecinId() != null || form.getInfirmierId() != null) {
            throw new IllegalArgumentException("Seuls les comptes médecin et infirmier peuvent être associés à une fiche professionnelle.");
        }
        return users.save(user);
    }

    @Transactional
    public void toggleActive(Long id, String currentLogin) {
        Utilisateur user = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));
        if (Boolean.TRUE.equals(user.getActif()) && user.getLogin().equals(currentLogin))
            throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte administrateur.");
        user.setActif(!Boolean.TRUE.equals(user.getActif()));
        users.save(user);
    }
}
