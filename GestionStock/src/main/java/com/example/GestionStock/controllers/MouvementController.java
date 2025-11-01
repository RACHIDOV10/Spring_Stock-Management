package com.example.GestionStock.controllers;

import com.example.GestionStock.entities.Mouvement;
import com.example.GestionStock.services.MouvementService;
import com.example.GestionStock.services.ArticleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/mouvements")
public class MouvementController {

    private final MouvementService mouvementService;
    private final ArticleService articleService; // for selecting articles in forms

    public MouvementController(MouvementService mouvementService, ArticleService articleService) {
        this.mouvementService = mouvementService;
        this.articleService = articleService;
    }

    // 1️ Show all mouvements with filters
    @GetMapping
    public String listMouvements(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {
        
        List<Mouvement> mouvements;
        
        if (type != null && !type.isEmpty() && startDate != null && endDate != null) {
            // Filter by type and date range
            mouvements = mouvementService.findByTypeAndDateMvtBetween(type, startDate, endDate);
        } else if (type != null && !type.isEmpty()) {
            // Filter by type only
            mouvements = mouvementService.findByType(type);
        } else if (startDate != null && endDate != null) {
            // Filter by date range only
            mouvements = mouvementService.findByDateMvtBetween(startDate, endDate);
        } else {
            // No filters - show all
            mouvements = mouvementService.findAll();
        }
        
        model.addAttribute("mouvements", mouvements);
        model.addAttribute("selectedType", type);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("movementTypes", mouvementService.getDistinctTypes());
        
        return "mouvements/list"; // Thymeleaf template
    }

    // 2️ Show form to create new mouvement
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("mouvement", new Mouvement());
        model.addAttribute("articles", articleService.findAll()); // choose article
        return "mouvements/create-full";
    }

    // 3️ Handle create form submission
    @PostMapping
    public String createMouvement(@ModelAttribute Mouvement mouvement) {
        mouvementService.save(mouvement);
        return "redirect:/mouvements";
    }

    // 4️ Show form to edit mouvement
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        mouvementService.findById(id).ifPresent(mouvement -> model.addAttribute("mouvement", mouvement));
        model.addAttribute("articles", articleService.findAll());
        return "mouvements/edit-full";
    }

    // 5⃣ Handle update form submission
    @PostMapping("/update/{id}")
    public String updateMouvement(@PathVariable Long id, @ModelAttribute Mouvement mouvement) {
        mouvement.setId(id);
        mouvementService.save(mouvement);
        return "redirect:/mouvements";
    }

    // 6️ Delete mouvement
    @GetMapping("/delete/{id}")
    public String deleteMouvement(@PathVariable Long id) {
        mouvementService.deleteById(id);
        return "redirect:/mouvements";
    }

    // 7️ Search mouvements by type (optional web filter)
    @GetMapping("/type/{type}")
    public String filterByType(@PathVariable String type, Model model) {
        model.addAttribute("mouvements", mouvementService.findByType(type));
        return "mouvements/list";
    }

    // 8️ Search mouvements by date range (optional web filter)
    @GetMapping("/search")
    public String searchByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            Model model) {
        model.addAttribute("mouvements", mouvementService.findByDateMvtBetween(start, end));
        return "mouvements/list";
    }
}
