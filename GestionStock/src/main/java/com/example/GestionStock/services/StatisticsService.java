package com.example.GestionStock.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsService {
    
    // Statistiques de rotation des stocks
    Map<String, Object> getStockRotationStats();
    Map<String, Object> getStockRotationByArticle(Long articleId);
    Map<String, Object> getStockRotationByCategory(String category);
    
    // Calcul des ruptures évitées
    Map<String, Object> getRupturePreventionStats();
    List<Map<String, Object>> getArticlesAtRisk();
    
    // Valeur de stock
    BigDecimal getTotalStockValue();
    Map<String, BigDecimal> getStockValueByCategory();
    Map<String, BigDecimal> getStockValueByArticle();
    
    // Statistiques générales
    Map<String, Object> getGeneralStats();
    
    // Statistiques par période
    Map<String, Object> getStatsByPeriod(LocalDate startDate, LocalDate endDate);
}




