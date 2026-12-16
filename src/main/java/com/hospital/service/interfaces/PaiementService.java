package com.hospital.service.interfaces;
import com.hospital.entity.Paiement; import java.util.List;
public interface PaiementService { List<Paiement> findAll(); Paiement findById(Long id); Paiement save(Paiement value); void delete(Long id); }
