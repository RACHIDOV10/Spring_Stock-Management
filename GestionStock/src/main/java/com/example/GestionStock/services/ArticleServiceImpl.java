package com.example.GestionStock.services;

import com.example.GestionStock.entities.Article;
import com.example.GestionStock.repositories.ArticleRepository;
import com.example.GestionStock.repositories.MouvementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final MouvementRepository mouvementRepository;

    // Constructor injection (preferred)
    public ArticleServiceImpl(ArticleRepository articleRepository, MouvementRepository mouvementRepository) {
        this.articleRepository = articleRepository;
        this.mouvementRepository = mouvementRepository;
    }

    @Override
    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    @Override
    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    @Override
    public Article save(Article article) {
        return articleRepository.save(article);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // Delete all mouvements associated with this article first (cascade delete)
        mouvementRepository.findByArticleId(id).forEach(mouvementRepository::delete);
        // Then delete the article
        articleRepository.deleteById(id);
    }

    @Override
    public List<Article> findByCategorie(String categorie) {
        return articleRepository.findByCategorie(categorie);
    }

    @Override
    public List<Article> findByStockLessThan(Integer seuilAlerte) {
        return articleRepository.findByStockLessThan(seuilAlerte);
    }

    @Override
    public List<Article> findByStockLessThanOrEqualToSeuilAlerte() {
        return articleRepository.findByStockLessThanOrEqualToSeuilAlerte();
    }

    @Override
    public long count() {
        return articleRepository.count();
    }

    @Override
    public long countByStockLessThan(Integer seuil) {
        return articleRepository.countByStockLessThan(seuil);
    }

    @Override
    public long countByStockLessThanOrEqualToSeuilAlerte() {
        return articleRepository.countByStockLessThanOrEqualToSeuilAlerte();
    }

    @Override
    public List<Article> findTop10ByOrderByIdDesc() {
        return articleRepository.findTop10ByOrderByIdDesc();
    }

    @Override
    public List<Object[]> countArticlesByCategory() {
        return articleRepository.countArticlesByCategory();
    }
}
