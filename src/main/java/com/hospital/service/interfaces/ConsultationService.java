package com.hospital.service.interfaces;
import com.hospital.entity.Consultation; import java.util.List;
public interface ConsultationService { List<Consultation> findAll(); Consultation findById(Long id); Consultation save(Consultation value); void delete(Long id); }
