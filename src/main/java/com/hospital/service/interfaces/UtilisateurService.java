package com.hospital.service.interfaces;
import com.hospital.entity.Utilisateur; import java.util.List;
public interface UtilisateurService { List<Utilisateur> findAll(); Utilisateur findById(Long id); Utilisateur save(Utilisateur value); void delete(Long id); }
