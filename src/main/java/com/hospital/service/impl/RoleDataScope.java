package com.hospital.service.impl;

import com.hospital.entity.Operation;
import com.hospital.entity.Patient;
import com.hospital.entity.RendezVous;
import com.hospital.entity.Utilisateur;
import com.hospital.repository.OperationInfirmierRepository;
import com.hospital.repository.OperationRepository;
import com.hospital.repository.RendezVousRepository;
import com.hospital.repository.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleDataScope {
    private final UtilisateurRepository users;
    private final RendezVousRepository appointments;
    private final OperationRepository operations;
    private final OperationInfirmierRepository assignments;

    public RoleDataScope(UtilisateurRepository users, RendezVousRepository appointments,
                         OperationRepository operations, OperationInfirmierRepository assignments) {
        this.users = users;
        this.appointments = appointments;
        this.operations = operations;
        this.assignments = assignments;
    }

    public List<RendezVous> appointmentsFor(Authentication auth) {
        if (hasRole(auth, "ADMIN") || hasRole(auth, "SECRETAIRE")) return appointments.findAll();
        Utilisateur user = currentUser(auth);
        if (hasRole(auth, "MEDECIN") && user.getMedecin() != null)
            return appointments.findAll().stream().filter(a -> a.getMedecin().getId().equals(user.getMedecin().getId())).toList();
        if (hasRole(auth, "INFIRMIER") && user.getInfirmier() != null)
            return appointments.findAll().stream().filter(a -> a.getInfirmier() != null && a.getInfirmier().getId().equals(user.getInfirmier().getId())).toList();
        return List.of();
    }

    public List<Operation> operationsFor(Authentication auth) {
        if (hasRole(auth, "ADMIN") || hasRole(auth, "SECRETAIRE")) return operations.findAll();
        Utilisateur user = currentUser(auth);
        if (hasRole(auth, "MEDECIN") && user.getMedecin() != null)
            return operations.findAll().stream().filter(o -> o.getMedecin().getId().equals(user.getMedecin().getId())).toList();
        if (hasRole(auth, "INFIRMIER") && user.getInfirmier() != null) {
            Set<Long> ids = assignments.findAll().stream().filter(a -> a.getInfirmier().getId().equals(user.getInfirmier().getId()))
                    .map(a -> a.getOperation().getId()).collect(Collectors.toSet());
            return operations.findAll().stream().filter(o -> ids.contains(o.getId())).toList();
        }
        return List.of();
    }

    public List<com.hospital.entity.Consultation> consultationsFor(Authentication auth, List<com.hospital.entity.Consultation> all) {
        if (hasRole(auth, "ADMIN") || hasRole(auth, "SECRETAIRE")) return all;
        Set<Long> appointmentIds = appointmentsFor(auth).stream().map(RendezVous::getId).collect(Collectors.toSet());
        return all.stream().filter(c -> c.getRendezVous() != null && appointmentIds.contains(c.getRendezVous().getId())).toList();
    }

    public List<Patient> patientsFor(Authentication auth, List<Patient> allPatients) {
        if (hasRole(auth, "ADMIN") || hasRole(auth, "SECRETAIRE")) return allPatients;
        Set<Long> patientIds = java.util.stream.Stream.concat(
                        appointmentsFor(auth).stream().map(a -> a.getPatient().getId()),
                        operationsFor(auth).stream().map(o -> o.getPatient().getId()))
                .collect(Collectors.toSet());
        return allPatients.stream().filter(p -> patientIds.contains(p.getId())).toList();
    }

    public void requirePatientAccess(Authentication auth, Long patientId) {
        boolean allowed = patientsFor(auth, java.util.stream.Stream.concat(
                        appointments.findAll().stream().map(RendezVous::getPatient),
                        operations.findAll().stream().map(Operation::getPatient)).distinct().toList())
                .stream().anyMatch(p -> p.getId().equals(patientId));
        if (!allowed) throw new AccessDeniedException("Dossier hors du périmètre du compte.");
    }

    public void requireAppointmentAccess(Authentication auth, Long appointmentId) {
        if (appointmentsFor(auth).stream().noneMatch(a -> a.getId().equals(appointmentId)))
            throw new AccessDeniedException("Rendez-vous hors du périmètre du compte.");
    }

    public void requireOperationAccess(Authentication auth, Long operationId) {
        if (operationsFor(auth).stream().noneMatch(o -> o.getId().equals(operationId)))
            throw new AccessDeniedException("Opération hors du périmètre du compte.");
    }

    public Long currentMedecinId(Authentication auth) {
        Utilisateur user = currentUser(auth);
        if (user.getMedecin() == null) throw new AccessDeniedException("Ce compte n'est pas rattaché à un médecin.");
        return user.getMedecin().getId();
    }

    private Utilisateur currentUser(Authentication auth) {
        return users.findByLoginAndActifTrue(auth.getName()).orElseThrow(() -> new AccessDeniedException("Compte inactif."));
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
