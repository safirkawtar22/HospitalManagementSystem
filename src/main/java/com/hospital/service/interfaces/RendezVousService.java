package com.hospital.service.interfaces;
import com.hospital.entity.RendezVous; import java.util.List;
public interface RendezVousService { List<RendezVous> findAll(); RendezVous findById(Long id); RendezVous save(RendezVous value); void delete(Long id); }
