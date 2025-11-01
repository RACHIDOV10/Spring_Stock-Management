package com.example.GestionStock.controllers;

import com.example.GestionStock.services.ArticleService;
import com.example.GestionStock.services.MouvementService;
import com.example.GestionStock.services.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/charts")
public class StatisticsController {

    private final ArticleService articleService;
    private final MouvementService mouvementService;
    private final StatisticsService statisticsService;

    public StatisticsController(ArticleService articleService, MouvementService mouvementService, StatisticsService statisticsService) {
        this.articleService = articleService;
        this.mouvementService = mouvementService;
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String charts(Model model) {
        // Get basic statistics
        Map<String, Object> generalStats = statisticsService.getGeneralStats();
        Map<String, Object> rotationStats = statisticsService.getStockRotationStats();
        Map<String, Object> rupturePreventionStats = statisticsService.getRupturePreventionStats();
        
        // Get articles by category for bar chart
        List<Object[]> articlesByCategory = articleService.countArticlesByCategory();
        
        // Get stock value by category
        Map<String, BigDecimal> stockValueByCategory = statisticsService.getStockValueByCategory();
        
        // Get articles at risk
        List<Map<String, Object>> articlesAtRisk = statisticsService.getArticlesAtRisk();
        
        // Add all statistics to model
        model.addAllAttributes(generalStats);
        model.addAllAttributes(rotationStats);
        model.addAllAttributes(rupturePreventionStats);
        model.addAttribute("articlesByCategory", articlesByCategory);
        model.addAttribute("stockValueByCategory", stockValueByCategory);
        model.addAttribute("articlesAtRisk", articlesAtRisk);
        
        return "charts";
    }
    
    @GetMapping("/period")
    public String chartsByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {
        
        Map<String, Object> periodStats = statisticsService.getStatsByPeriod(startDate, endDate);
        model.addAllAttributes(periodStats);
        
        return "charts";
    }
}
