package com.example.GestionStock.controllers;

import com.example.GestionStock.services.ArticleService;
import com.example.GestionStock.services.FournisseurService;
import com.example.GestionStock.services.MouvementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ArticleService articleService;
    private final FournisseurService fournisseurService;
    private final MouvementService mouvementService;

    public HomeController(ArticleService articleService, FournisseurService fournisseurService, MouvementService mouvementService) {
        this.articleService = articleService;
        this.fournisseurService = fournisseurService;
        this.mouvementService = mouvementService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Get statistics for dashboard
        long totalArticles = articleService.count();
        long totalFournisseurs = fournisseurService.count();
        long totalMouvements = mouvementService.count();
        long lowStockArticles = articleService.countByStockLessThanOrEqualToSeuilAlerte();

        model.addAttribute("totalArticles", totalArticles);
        model.addAttribute("totalFournisseurs", totalFournisseurs);
        model.addAttribute("totalMouvements", totalMouvements);
        model.addAttribute("lowStockArticles", lowStockArticles);
        
        // Get recent articles for dashboard table
        model.addAttribute("recentArticles", articleService.findTop10ByOrderByIdDesc());

        return "index";
    }
}
