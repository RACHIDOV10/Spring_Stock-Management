package com.example.GestionStock.services;

import com.example.GestionStock.entities.Article;

import java.util.List;
import java.util.Optional;

public interface ArticleService {
    List<Article> findAll();
    Optional<Article> findById(Long id);
    Article save(Article article);
    void deleteById(Long id);

    // Methods that mirror your repository queries
    List<Article> findByCategorie(String categorie);
    List<Article> findByStockLessThan(Integer seuilAlerte);
    List<Article> findByStockLessThanOrEqualToSeuilAlerte();
    long count();
    long countByStockLessThan(Integer seuil);
    long countByStockLessThanOrEqualToSeuilAlerte();
    List<Article> findTop10ByOrderByIdDesc();
    List<Object[]> countArticlesByCategory();

    
}
