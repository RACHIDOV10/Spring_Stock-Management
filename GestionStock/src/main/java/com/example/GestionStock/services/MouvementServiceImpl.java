package com.example.GestionStock.services;

import com.example.GestionStock.entities.Mouvement;
import com.example.GestionStock.entities.Article;
import com.example.GestionStock.repositories.MouvementRepository;
import com.example.GestionStock.repositories.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MouvementServiceImpl implements MouvementService {

    private final MouvementRepository mouvementRepository;
    private final ArticleRepository articleRepository;

    public MouvementServiceImpl(MouvementRepository mouvementRepository, ArticleRepository articleRepository) {
        this.mouvementRepository = mouvementRepository;
        this.articleRepository = articleRepository;
    }

    @Override
    public List<Mouvement> findAll() {
        return mouvementRepository.findAll();
    }

    @Override
    public Optional<Mouvement> findById(Long id) {
        return mouvementRepository.findById(id);
    }

    @Override
    @Transactional
    public Mouvement save(Mouvement mouvement) {
        // Sauvegarder le mouvement d'abord
        Mouvement savedMouvement = mouvementRepository.save(mouvement);
        
        // Mettre à jour le stock de l'article
        if (savedMouvement.getArticle() != null) {
            Article article = savedMouvement.getArticle();
            int currentStock = article.getStock();
            int movementQuantity = savedMouvement.getQuantite();
            
            // Mettre à jour le stock selon le type de mouvement
            if ("ENTREE".equals(savedMouvement.getType())) {
                // Pour une entrée, augmenter le stock
                article.setStock(currentStock + movementQuantity);
            } else if ("SORTIE".equals(savedMouvement.getType())) {
                // Pour une sortie, diminuer le stock (avec vérification)
                int newStock = currentStock - movementQuantity;
                if (newStock >= 0) {
                    article.setStock(newStock);
                } else {
                    // Si le stock devient négatif, le mettre à 0
                    article.setStock(0);
                }
            }
            
            // Sauvegarder l'article avec le nouveau stock
            articleRepository.save(article);
        }
        
        return savedMouvement;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // Récupérer le mouvement avant suppression
        Optional<Mouvement> mouvementOpt = mouvementRepository.findById(id);
        if (mouvementOpt.isPresent()) {
            Mouvement mouvement = mouvementOpt.get();
            
            // Annuler l'effet du mouvement sur le stock
            if (mouvement.getArticle() != null) {
                Article article = mouvement.getArticle();
                int currentStock = article.getStock();
                int movementQuantity = mouvement.getQuantite();
                
                // Annuler l'effet selon le type de mouvement
                if ("ENTREE".equals(mouvement.getType())) {
                    // Pour une entrée supprimée, diminuer le stock
                    int newStock = currentStock - movementQuantity;
                    article.setStock(Math.max(0, newStock));
                } else if ("SORTIE".equals(mouvement.getType())) {
                    // Pour une sortie supprimée, augmenter le stock
                    article.setStock(currentStock + movementQuantity);
                }
                
                // Sauvegarder l'article avec le stock corrigé
                articleRepository.save(article);
            }
            
            // Supprimer le mouvement
            mouvementRepository.deleteById(id);
        }
    }

    @Override
    public List<Mouvement> findByType(String type) {
        return mouvementRepository.findByType(type);
    }

    @Override
    public List<Mouvement> findByDateMvtBetween(LocalDate start, LocalDate end) {
        return mouvementRepository.findByDateMvtBetween(start, end);
    }

    @Override
    public List<Mouvement> findByTypeAndDateMvtBetween(String type, LocalDate start, LocalDate end) {
        return mouvementRepository.findByTypeAndDateMvtBetween(type, start, end);
    }

    @Override
    public List<String> getDistinctTypes() {
        return mouvementRepository.findDistinctTypes();
    }

    @Override
    public long count() {
        return mouvementRepository.count();
    }
}
