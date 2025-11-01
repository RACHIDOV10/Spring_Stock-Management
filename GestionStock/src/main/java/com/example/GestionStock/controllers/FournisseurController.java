package com.example.GestionStock.controllers;

import com.example.GestionStock.entities.Fournisseur;
import com.example.GestionStock.services.FournisseurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {

    private final FournisseurService fournisseurService;

    public FournisseurController(FournisseurService fournisseurService) {
        this.fournisseurService = fournisseurService;
    }

    // 1️ Show all fournisseurs
    @GetMapping
    public String listFournisseurs(Model model) {
        model.addAttribute("fournisseurs", fournisseurService.findAll());
        return "fournisseurs/list"; // Thymeleaf template
    }

    // 2️ Show form to create new fournisseur
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        return "fournisseurs/create";
    }

    // 3️ Handle create form submission
    @PostMapping
    public String createFournisseur(@ModelAttribute Fournisseur fournisseur) {
        fournisseurService.save(fournisseur);
        return "redirect:/fournisseurs";
    }

    // 4️ Show form to edit fournisseur
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("title", "Modifier Fournisseur");
        fournisseurService.findById(id).ifPresent(fournisseur -> model.addAttribute("fournisseur", fournisseur));
        return "fournisseurs/edit";
    }

    // 5️ Handle update form submission
    @PostMapping("/update/{id}")
    public String updateFournisseur(@PathVariable Long id, @ModelAttribute Fournisseur fournisseur) {
        fournisseur.setId(id);
        fournisseurService.save(fournisseur);
        return "redirect:/fournisseurs";
    }

    // 6️ Delete fournisseur
    @GetMapping("/delete/{id}")
    public String deleteFournisseur(@PathVariable Long id) {
        fournisseurService.deleteById(id);
        return "redirect:/fournisseurs";
    }
}
