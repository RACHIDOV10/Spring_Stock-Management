package com.example.GestionStock.services;

import com.example.GestionStock.entities.Article;
import com.example.GestionStock.entities.Mouvement;
import com.example.GestionStock.repositories.ArticleRepository;
import com.example.GestionStock.repositories.MouvementRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final ArticleRepository articleRepository;
    private final MouvementRepository mouvementRepository;

    public StatisticsServiceImpl(ArticleRepository articleRepository, MouvementRepository mouvementRepository) {
        this.articleRepository = articleRepository;
        this.mouvementRepository = mouvementRepository;
    }

    @Override
    public Map<String, Object> getStockRotationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Article> articles = articleRepository.findAll();
        List<Mouvement> mouvements = mouvementRepository.findAll();
        
        // Calcul du taux de rotation moyen selon la formule correcte
        double totalRotationRate = 0;
        int articlesWithMovements = 0;
        
        for (Article article : articles) {
            List<Mouvement> articleMovements = mouvements.stream()
                    .filter(m -> m.getArticle() != null && m.getArticle().getId() == article.getId())
                    .collect(Collectors.toList());
            
            if (!articleMovements.isEmpty()) {
                // Calculer la quantité totale sortie sur la période
                long totalOut = articleMovements.stream()
                        .filter(m -> "SORTIE".equals(m.getType()))
                        .mapToInt(Mouvement::getQuantite)
                        .sum();
                
                // Calculer le stock moyen (stock initial + stock final) / 2
                // Pour simplifier, on utilise le stock actuel comme stock final
                // et on estime le stock initial en ajoutant les sorties et en retirant les entrées
                long totalIn = articleMovements.stream()
                        .filter(m -> "ENTREE".equals(m.getType()))
                        .mapToInt(Mouvement::getQuantite)
                        .sum();
                
                // Stock initial estimé = stock actuel + sorties - entrées
                long estimatedInitialStock = article.getStock() + totalOut - totalIn;
                
                // Stock moyen = (stock initial + stock final) / 2
                double averageStock = (estimatedInitialStock + article.getStock()) / 2.0;
                
                if (averageStock > 0 && totalOut > 0) {
                    // Taux de rotation = Quantité totale sortie / Stock moyen
                    double rotationRate = (double) totalOut / averageStock;
                    totalRotationRate += rotationRate;
                    articlesWithMovements++;
                }
            }
        }
        
        double averageRotationRate = articlesWithMovements > 0 ? totalRotationRate / articlesWithMovements : 0;
        
        stats.put("averageRotationRate", BigDecimal.valueOf(averageRotationRate).setScale(2, RoundingMode.HALF_UP));
        stats.put("totalArticles", articles.size());
        stats.put("articlesWithMovements", articlesWithMovements);
        
        return stats;
    }

    @Override
    public Map<String, Object> getStockRotationByArticle(Long articleId) {
        Map<String, Object> stats = new HashMap<>();
        
        Optional<Article> articleOpt = articleRepository.findById(articleId);
        if (articleOpt.isPresent()) {
            Article article = articleOpt.get();
            List<Mouvement> movements = mouvementRepository.findAll().stream()
                    .filter(m -> m.getArticle() != null && m.getArticle().getId() == articleId)
                    .collect(Collectors.toList());
            
            long totalOut = movements.stream()
                    .filter(m -> "SORTIE".equals(m.getType()))
                    .mapToInt(Mouvement::getQuantite)
                    .sum();
            
            long totalIn = movements.stream()
                    .filter(m -> "ENTREE".equals(m.getType()))
                    .mapToInt(Mouvement::getQuantite)
                    .sum();
            
            // Calculer le stock moyen selon la formule correcte
            long estimatedInitialStock = article.getStock() + totalOut - totalIn;
            double averageStock = (estimatedInitialStock + article.getStock()) / 2.0;
            
            double rotationRate = averageStock > 0 && totalOut > 0 ? (double) totalOut / averageStock : 0;
            
            stats.put("article", article);
            stats.put("totalOut", totalOut);
            stats.put("totalIn", totalIn);
            stats.put("currentStock", article.getStock());
            stats.put("rotationRate", BigDecimal.valueOf(rotationRate).setScale(2, RoundingMode.HALF_UP));
        }
        
        return stats;
    }

    @Override
    public Map<String, Object> getStockRotationByCategory(String category) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Article> articles = articleRepository.findByCategorie(category);
        List<Mouvement> mouvements = mouvementRepository.findAll();
        
        double totalRotationRate = 0;
        int articlesWithMovements = 0;
        
        for (Article article : articles) {
            List<Mouvement> articleMovements = mouvements.stream()
                    .filter(m -> m.getArticle() != null && m.getArticle().getId() == article.getId())
                    .collect(Collectors.toList());
            
            if (!articleMovements.isEmpty()) {
                long totalOut = articleMovements.stream()
                        .filter(m -> "SORTIE".equals(m.getType()))
                        .mapToInt(Mouvement::getQuantite)
                        .sum();
                
                if (article.getStock() > 0) {
                    double rotationRate = (double) totalOut / article.getStock();
                    totalRotationRate += rotationRate;
                    articlesWithMovements++;
                }
            }
        }
        
        double averageRotationRate = articlesWithMovements > 0 ? totalRotationRate / articlesWithMovements : 0;
        
        stats.put("category", category);
        stats.put("averageRotationRate", BigDecimal.valueOf(averageRotationRate).setScale(2, RoundingMode.HALF_UP));
        stats.put("totalArticles", articles.size());
        stats.put("articlesWithMovements", articlesWithMovements);
        
        return stats;
    }

    @Override
    public Map<String, Object> getRupturePreventionStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Article> lowStockArticles = articleRepository.findByStockLessThanOrEqualToSeuilAlerte();
        List<Article> allArticles = articleRepository.findAll();
        
        // Calculer les articles à risque (stock < seuil d'alerte)
        int totalAtRisk = lowStockArticles.size();
        double riskPercentage = allArticles.size() > 0 ? 
                (double) totalAtRisk / allArticles.size() * 100 : 0;
        
        // Calculer les ruptures évitées (articles réapprovisionnés après avoir été en stock faible)
        List<Mouvement> recentMovements = mouvementRepository.findByDateMvtBetween(
                LocalDate.now().minusDays(30), LocalDate.now());
        
        // Compter les mouvements ENTREE qui ont évité une rupture
        // Un mouvement évite une rupture s'il augmente le stock d'un article qui était au seuil d'alerte ou en dessous
        long preventedRuptures = recentMovements.stream()
                .filter(m -> "ENTREE".equals(m.getType()))
                .filter(m -> m.getArticle() != null)
                .filter(m -> {
                    // Vérifier si le mouvement a été fait pour un article qui était à risque
                    // On considère qu'un mouvement ENTREE évite une rupture si le stock actuel est maintenant au-dessus du seuil
                    Article article = m.getArticle();
                    // Calculer le stock avant le mouvement en soustrayant la quantité du mouvement
                    int previousStock = article.getStock() - m.getQuantite();
                    // Vérifier si l'article avait un seuil d'alerte et était en dessous ou au niveau avant le mouvement
                    if (article.getSeuilAlerte() != null) {
                        return previousStock <= article.getSeuilAlerte() && article.getStock() > article.getSeuilAlerte();
                    }
                    // Sinon, utiliser un seuil par défaut de 10
                    return previousStock <= 10 && article.getStock() > 10;
                })
                .count();
        
        stats.put("totalAtRisk", totalAtRisk);
        stats.put("riskPercentage", BigDecimal.valueOf(riskPercentage).setScale(1, RoundingMode.HALF_UP));
        stats.put("preventedRuptures", preventedRuptures);
        stats.put("totalArticles", allArticles.size());
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getArticlesAtRisk() {
        List<Article> lowStockArticles = articleRepository.findByStockLessThanOrEqualToSeuilAlerte();
        
        return lowStockArticles.stream().map(article -> {
            Map<String, Object> articleRisk = new HashMap<>();
            articleRisk.put("article", article);
            articleRisk.put("currentStock", article.getStock());
            articleRisk.put("riskLevel", article.getStock() <= 3 ? "CRITIQUE" : 
                          article.getStock() <= 5 ? "ÉLEVÉ" : "MODÉRÉ");
            return articleRisk;
        }).collect(Collectors.toList());
    }

    @Override
    public BigDecimal getTotalStockValue() {
        List<Article> articles = articleRepository.findAll();
        
        return articles.stream()
                .map(article -> BigDecimal.valueOf(article.getPrix() != null ? article.getPrix() : 0.0)
                        .multiply(BigDecimal.valueOf(article.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Map<String, BigDecimal> getStockValueByCategory() {
        List<Article> articles = articleRepository.findAll();
        
        return articles.stream()
                .collect(Collectors.groupingBy(
                        Article::getCategorie,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                article -> BigDecimal.valueOf(article.getPrix() != null ? article.getPrix() : 0.0)
                                        .multiply(BigDecimal.valueOf(article.getStock())),
                                BigDecimal::add
                        )
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().setScale(2, RoundingMode.HALF_UP)
                ));
    }

    @Override
    public Map<String, BigDecimal> getStockValueByArticle() {
        List<Article> articles = articleRepository.findAll();
        
        return articles.stream()
                .collect(Collectors.toMap(
                        Article::getDesignation,
                        article -> BigDecimal.valueOf(article.getPrix() != null ? article.getPrix() : 0.0)
                                .multiply(BigDecimal.valueOf(article.getStock()))
                                .setScale(2, RoundingMode.HALF_UP)
                ));
    }

    @Override
    public Map<String, Object> getGeneralStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalArticles = articleRepository.count();
        long totalMovements = mouvementRepository.count();
        long lowStockCount = articleRepository.countByStockLessThan(10);
        BigDecimal totalValue = getTotalStockValue();
        
        stats.put("totalArticles", totalArticles);
        stats.put("totalMovements", totalMovements);
        stats.put("lowStockCount", lowStockCount);
        stats.put("totalStockValue", totalValue);
        stats.put("averageValuePerArticle", totalArticles > 0 ? 
                totalValue.divide(BigDecimal.valueOf(totalArticles), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        
        return stats;
    }

    @Override
    public Map<String, Object> getStatsByPeriod(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Mouvement> periodMovements = mouvementRepository.findByDateMvtBetween(startDate, endDate);
        
        long totalMovements = periodMovements.size();
        long entries = periodMovements.stream().filter(m -> "ENTREE".equals(m.getType())).count();
        long exits = periodMovements.stream().filter(m -> "SORTIE".equals(m.getType())).count();
        
        int totalQuantityIn = periodMovements.stream()
                .filter(m -> "ENTREE".equals(m.getType()))
                .mapToInt(Mouvement::getQuantite)
                .sum();
        
        int totalQuantityOut = periodMovements.stream()
                .filter(m -> "SORTIE".equals(m.getType()))
                .mapToInt(Mouvement::getQuantite)
                .sum();
        
        stats.put("totalMovements", totalMovements);
        stats.put("entries", entries);
        stats.put("exits", exits);
        stats.put("totalQuantityIn", totalQuantityIn);
        stats.put("totalQuantityOut", totalQuantityOut);
        stats.put("netQuantity", totalQuantityIn - totalQuantityOut);
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        
        return stats;
    }
}
