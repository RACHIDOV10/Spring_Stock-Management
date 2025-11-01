package com.example.GestionStock.controllers;

import com.example.GestionStock.entities.Article;
import com.example.GestionStock.services.ArticleService;
import com.example.GestionStock.services.FournisseurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final FournisseurService fournisseurService;

    public ArticleController(ArticleService articleService, FournisseurService fournisseurService) {
        this.articleService = articleService;
        this.fournisseurService = fournisseurService;
    }

    // 1⃣ List all articles
    @GetMapping
    public String listArticles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        // Get unique categories for filter dropdown
        List<String> categories = articleService.findAll().stream()
                .map(Article::getCategorie)
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("categories", categories);
        return "articles/list";
    }

    // 2⃣ Show form to create new article
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        return "articles/create";
    }

    // 3️ Handle create form submission
    @PostMapping
    public String createArticle(@ModelAttribute Article article) {
        articleService.save(article);
        return "redirect:/articles";
    }

    // 4️ Show form to edit article
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        articleService.findById(id).ifPresent(article -> model.addAttribute("article", article));
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        return "articles/edit";
    }

    // 5⃣ Handle update form submission
    @PostMapping("/update/{id}")
    public String updateArticle(@PathVariable Long id, @ModelAttribute Article article) {
        article.setId(id);
        articleService.save(article);
        return "redirect:/articles";
    }

    // 6️ Delete article
    @GetMapping("/delete/{id}")
    public String deleteArticle(@PathVariable Long id) {
        articleService.deleteById(id);
        return "redirect:/articles";
    }

    // 7️ Filter by category
    @GetMapping("/category/{categorie}")
    public String filterByCategory(@PathVariable String categorie, Model model) {
        model.addAttribute("articles", articleService.findByCategorie(categorie));
        // Get unique categories for filter dropdown
        List<String> categories = articleService.findAll().stream()
                .map(Article::getCategorie)
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("categories", categories);
        return "articles/list";
    }

    // 8️ Filter by low stock with enhanced alerts
    @GetMapping("/low-stock")
    public String filterLowStock(Model model) {
        List<Article> lowStockArticles = articleService.findByStockLessThanOrEqualToSeuilAlerte();
        
        // Add risk level calculation
        List<Map<String, Object>> articlesWithRisk = lowStockArticles.stream().map(article -> {
            Map<String, Object> articleRisk = new HashMap<>();
            articleRisk.put("article", article);
            articleRisk.put("currentStock", article.getStock());
            // Calculer le niveau de risque basé sur le seuil d'alerte
            Integer seuilAlerte = article.getSeuilAlerte();
            String riskLevel = "MODÉRÉ";
            if (seuilAlerte != null) {
                if (article.getStock() <= 0) {
                    riskLevel = "RUPTURE";
                } else if (article.getStock() <= seuilAlerte * 0.5) {
                    riskLevel = "CRITIQUE";
                } else if (article.getStock() <= seuilAlerte) {
                    riskLevel = "ÉLEVÉ";
                }
            }
            articleRisk.put("riskLevel", riskLevel);
            articleRisk.put("daysUntilRupture", calculateDaysUntilRupture(article));
            return articleRisk;
        }).collect(java.util.stream.Collectors.toList());
        
        model.addAttribute("articlesWithRisk", articlesWithRisk);
        model.addAttribute("seuil", "Seuil d'alerte individuel");
        model.addAttribute("totalAtRisk", lowStockArticles.size());
        
        // Get unique categories for filter dropdown
        List<String> categories = articleService.findAll().stream()
                .map(Article::getCategorie)
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("categories", categories);
        
        return "articles/low-stock";
    }
    
    // Helper method to calculate days until rupture
    private int calculateDaysUntilRupture(Article article) {
        // Simple calculation based on average daily consumption
        // This could be enhanced with historical data analysis
        if (article.getStock() <= 0) return 0;
        
        // Assume average consumption of 1 unit per day for demonstration
        // In a real application, this would be calculated from historical movements
        return article.getStock();
    }
}
