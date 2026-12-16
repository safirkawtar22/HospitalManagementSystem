package com.hospital.service.interfaces;
import com.hospital.entity.Disponibilite; import java.util.List;
public interface DisponibiliteService { List<Disponibilite> findAll(); Disponibilite findById(Long id); Disponibilite save(Disponibilite value); void delete(Long id); }
