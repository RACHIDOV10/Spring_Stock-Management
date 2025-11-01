package com.example.GestionStock.repositories;

import com.example.GestionStock.entities.Mouvement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface MouvementRepository extends JpaRepository<Mouvement,Long> {

    List<Mouvement> findByType (String type);

    List<Mouvement> findByDateMvtBetween(LocalDate start, LocalDate end);
    
    List<Mouvement> findByTypeAndDateMvtBetween(String type, LocalDate start, LocalDate end);
    
    @Query("SELECT DISTINCT m.type FROM Mouvement m ORDER BY m.type")
    List<String> findDistinctTypes();
    
    List<Mouvement> findByArticleId(Long articleId);
}
