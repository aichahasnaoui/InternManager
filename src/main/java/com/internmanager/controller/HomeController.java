package com.internmanager.controller;

import com.internmanager.dao.*;
import com.internmanager.model.EtatStage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class HomeController {

    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    public HomeController(EtudiantRepository etudiants, EntrepriseRepository entreprises, StageRepository stages) {
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.stages = stages;
    }

    @GetMapping("/")
    public String dashboard(Model m) {
        m.addAttribute("nbEtudiants", etudiants.count());
        m.addAttribute("nbEntreprises", entreprises.count());
        m.addAttribute("nbStages", stages.count());
        long propose = stages.countByEtat(EtatStage.PROPOSE);
        long affecte = stages.countByEtat(EtatStage.AFFECTE);
        long termine = stages.countByEtat(EtatStage.TERMINE);
        m.addAttribute("nbPropose", propose);
        m.addAttribute("nbAffecte", affecte);
        m.addAttribute("nbTermine", termine);
        m.addAttribute("sansStage", etudiants.findSansStageEnCours().size());

        Map<String, Long> secteurs = new LinkedHashMap<>();
        for (Object[] row : entreprises.countBySecteur()) secteurs.put((String) row[0], (Long) row[1]);
        m.addAttribute("secteurs", secteurs);

        LocalDate today = LocalDate.now();
        m.addAttribute("aClore", stages.findAClore(today));
        m.addAttribute("finProche", stages.findFinProche(today, today.plusDays(30)));
        m.addAttribute("moyenne", stages.moyenneNotes());
        m.addAttribute("recents", stages.findAll().stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId())).limit(5).toList());
        m.addAttribute("nav", "home");
        return "home";
    }
}
