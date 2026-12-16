package com.hospital.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String destination = authentication.getAuthorities().stream().map(a -> a.getAuthority()).findFirst()
                .map(role -> switch (role) {
                    case "ROLE_ADMIN" -> "/dashboard/admin";
                    case "ROLE_SECRETAIRE" -> "/dashboard/secretaire";
                    case "ROLE_MEDECIN" -> "/dashboard/medecin";
                    case "ROLE_INFIRMIER" -> "/dashboard/infirmier";
                    default -> "/403";
                }).orElse("/403");
        response.sendRedirect(request.getContextPath() + destination);
    }
}
