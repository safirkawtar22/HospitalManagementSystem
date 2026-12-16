package com.hospital.config;

import com.hospital.entity.Utilisateur;
import com.hospital.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class InitialAdminInitializer implements ApplicationRunner {
    private final UtilisateurRepository users;
    private final PasswordEncoder encoder;
    private final String login;
    private final String password;

    public InitialAdminInitializer(UtilisateurRepository users, PasswordEncoder encoder,
            @Value("${app.bootstrap-admin-login:}") String login,
            @Value("${app.bootstrap-admin-password:}") String password) {
        this.users=users; this.encoder=encoder; this.login=login; this.password=password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() != 0 || login.isBlank() || password.isBlank()) return;
        Utilisateur admin=new Utilisateur();
        admin.setLogin(login.trim());
        admin.setMotDePasseHash(encoder.encode(password));
        admin.setRole("ADMIN");
        admin.setActif(true);
        users.save(admin);
        System.out.println("[HMS] Compte administrateur initial créé pour : " + login.trim());
    }
}
