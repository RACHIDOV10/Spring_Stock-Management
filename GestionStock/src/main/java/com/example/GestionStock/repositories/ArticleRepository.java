package com.example.GestionStock.repositories;

import com.example.GestionStock.entities.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article,Long> {

    List<Article> findByCategorie(String categorie);

    List<Article> findByStockLessThan(Integer seuil);
    
    @Query("SELECT a FROM Article a WHERE a.stock <= a.seuilAlerte AND a.seuilAlerte IS NOT NULL")
    List<Article> findByStockLessThanOrEqualToSeuilAlerte();
    
    long countByStockLessThan(Integer seuil);
    
    @Query("SELECT COUNT(a) FROM Article a WHERE a.stock <= a.seuilAlerte AND a.seuilAlerte IS NOT NULL")
    long countByStockLessThanOrEqualToSeuilAlerte();
    
    List<Article> findTop10ByOrderByIdDesc();

    @Query("SELECT a.categorie, COUNT(a) FROM Article a GROUP BY a.categorie")
    List<Object[]> countArticlesByCategory();

}
