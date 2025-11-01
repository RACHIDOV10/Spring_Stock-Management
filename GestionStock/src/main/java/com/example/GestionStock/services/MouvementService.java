package com.example.GestionStock.services;

import com.example.GestionStock.entities.Mouvement;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MouvementService {
    List<Mouvement> findAll();
    Optional<Mouvement> findById(Long id);
    Mouvement save(Mouvement mouvement);
    void deleteById(Long id);

    // Methods that mirror your repository queries
    List<Mouvement> findByType(String type);
    List<Mouvement> findByDateMvtBetween(LocalDate start, LocalDate end);
    List<Mouvement> findByTypeAndDateMvtBetween(String type, LocalDate start, LocalDate end);
    List<String> getDistinctTypes();
    long count();
}
