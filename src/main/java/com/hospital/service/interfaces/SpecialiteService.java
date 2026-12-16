package com.hospital.service.interfaces;
import com.hospital.entity.Specialite; import java.util.List;
public interface SpecialiteService { List<Specialite> findAll(); Specialite findById(Long id); Specialite save(Specialite value); void delete(Long id); }
