package com.hospital.config;

import com.hospital.repository.UtilisateurRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UtilisateurRepository repository) {
        return login -> repository.findByLoginAndActifTrue(login)
                .map(user -> User.withUsername(user.getLogin())
                        .password(user.getMotDePasseHash())
                        .roles(user.getRole().replace("ROLE_", ""))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu ou inactif"));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            RoleBasedAuthenticationSuccessHandler successHandler) throws Exception {
        return http.authorizeHttpRequests(a -> a
                        .requestMatchers("/login", "/403", "/css/**", "/js/**", "/images/**", "/error").permitAll()
                        .requestMatchers("/dashboard/admin", "/utilisateurs/**", "/specialites/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/salles/**").hasAnyRole("ADMIN", "SECRETAIRE")
                        .requestMatchers("/dashboard/secretaire").hasRole("SECRETAIRE")
                        .requestMatchers("/dashboard/medecin").hasRole("MEDECIN")
                        .requestMatchers("/dashboard/infirmier").hasRole("INFIRMIER")
                        .requestMatchers("/paiements/**").hasAnyRole("ADMIN", "SECRETAIRE")
                        .requestMatchers("/infirmiers/**", "/medecins/**").hasAnyRole("ADMIN", "SECRETAIRE")
                        .requestMatchers("/patients/**").hasAnyRole("ADMIN", "SECRETAIRE", "MEDECIN", "INFIRMIER")
                        .requestMatchers("/consultations/**").hasAnyRole("ADMIN", "MEDECIN")
                        .requestMatchers("/ordonnances/**").hasRole("MEDECIN")
                        .requestMatchers("/operations/**", "/rendez-vous/**").hasAnyRole("ADMIN", "MEDECIN", "SECRETAIRE", "INFIRMIER")
                        .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login").successHandler(successHandler).permitAll())
                .exceptionHandling(e -> e.accessDeniedPage("/403"))
                .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll())
                .build();
    }
}
