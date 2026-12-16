package com.hospital.repository;
import com.hospital.entity.Utilisateur; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface UtilisateurRepository extends JpaRepository<Utilisateur,Long>{
 Optional<Utilisateur> findByLoginAndActifTrue(String login);
 boolean existsByMedecin_IdAndIdNot(Long medecinId, Long id);
 boolean existsByInfirmier_IdAndIdNot(Long infirmierId, Long id);
}
