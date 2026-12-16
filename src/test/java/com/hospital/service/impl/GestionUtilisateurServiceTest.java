package com.hospital.service.impl;

import com.hospital.dto.UtilisateurForm;
import com.hospital.entity.Utilisateur;
import com.hospital.repository.InfirmierRepository;
import com.hospital.repository.MedecinRepository;
import com.hospital.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestionUtilisateurServiceTest {
    @Mock private UtilisateurRepository users;
    @Mock private MedecinRepository doctors;
    @Mock private InfirmierRepository nurses;
    @Mock private PasswordEncoder encoder;

    private GestionUtilisateurService service;

    @BeforeEach
    void setUp() {
        service = new GestionUtilisateurService(users, doctors, nurses, encoder);
    }

    @Test
    void rejectsRolesOutsideTheFourSupportedRoles() {
        UtilisateurForm form = form("VISITEUR");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.save(form));

        assertEquals("Le rôle sélectionné est invalide.", error.getMessage());
    }

    @Test
    void requiresAnExistingDoctorProfileForDoctorAccounts() {
        when(users.findAll()).thenReturn(List.of());
        when(encoder.encode(anyString())).thenReturn("bcrypt-hash");
        UtilisateurForm form = form("MEDECIN");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.save(form));

        assertEquals("Sélectionnez une fiche médecin et uniquement celle-ci.", error.getMessage());
    }

    @Test
    void hashesPasswordsWhenCreatingSecretaryAccounts() {
        when(users.findAll()).thenReturn(List.of());
        when(encoder.encode("secure-initial-password")).thenReturn("bcrypt-hash");
        when(users.save(any(Utilisateur.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UtilisateurForm form = form("SECRETAIRE");

        Utilisateur saved = service.save(form);

        assertEquals("bcrypt-hash", saved.getMotDePasseHash());
        assertEquals("SECRETAIRE", saved.getRole());
    }

    private UtilisateurForm form(String role) {
        UtilisateurForm form = new UtilisateurForm();
        form.setRole(role);
        form.setNom("Test");
        form.setPrenom("Utilisateur");
        form.setLogin("test-user");
        form.setMotDePasse("secure-initial-password");
        form.setConfirmation("secure-initial-password");
        form.setActif(true);
        return form;
    }
}
