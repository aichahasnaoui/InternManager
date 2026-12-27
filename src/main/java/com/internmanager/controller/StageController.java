package com.internmanager.controller;

import com.internmanager.dao.EntrepriseRepository;
import com.internmanager.dao.EtudiantRepository;
import com.internmanager.dao.StageRepository;
import com.internmanager.model.EtatStage;
import com.internmanager.model.Stage;
import com.internmanager.service.AiService;
import com.internmanager.service.StageService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.PrintWriter;

@Controller
@RequestMapping("/stages")
public class StageController {

    private final StageRepository repo;
    private final EntrepriseRepository entreprises;
    private final EtudiantRepository etudiants;
    private final StageService service;
    private final AiService ai;

    public StageController(StageRepository repo, EntrepriseRepository entreprises, EtudiantRepository etudiants,
                           StageService service, AiService ai) {
        this.repo = repo;
        this.entreprises = entreprises;
        this.etudiants = etudiants;
        this.service = service;
        this.ai = ai;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) EtatStage etat, @RequestParam(required = false) String q, Model m) {
        m.addAttribute("stages", repo.search(etat, q == null ? "" : q.trim()));
        m.addAttribute("etat", etat);
        m.addAttribute("q", q);
        m.addAttribute("etats", EtatStage.values());
        m.addAttribute("nav", "stages");
        return "stages/liste";
    }

    private String formulaire(Model m) {
        m.addAttribute("entreprises", entreprises.findAll());
        m.addAttribute("nav", "stages");
        return "stages/form";
    }

    @GetMapping("/nouveau")
    public String nouveau(@RequestParam(required = false) Long entrepriseId, Model m) {
        Stage s = new Stage();
        if (entrepriseId != null) s.setEntreprise(entreprises.findById(entrepriseId).orElse(null));
        m.addAttribute("stage", s);
        return formulaire(m);
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model m) {
        m.addAttribute("stage", repo.findById(id).orElseThrow());
        return formulaire(m);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Stage stage, BindingResult br, Model m, RedirectAttributes ra) {
        if (stage.getEntreprise() == null || stage.getEntreprise().getId() == null) {
            br.rejectValue("entreprise", "required", "Veuillez choisir une entreprise");
        }
        if (br.hasErrors()) return formulaire(m);

        Stage cible = stage;
        if (stage.getId() != null) { // edition : on conserve etat, etudiant, note...
            cible = repo.findById(stage.getId()).orElseThrow();
            cible.setSujet(stage.getSujet());
            cible.setDescription(stage.getDescription());
            cible.setDateDebut(stage.getDateDebut());
            cible.setDateFin(stage.getDateFin());
            cible.setEntreprise(stage.getEntreprise());
        } else {
            cible.setEtat(EtatStage.PROPOSE);
        }
        cible.setEntreprise(entreprises.getReferenceById(stage.getEntreprise().getId()));
        repo.save(cible);
        ra.addFlashAttribute("success", "Stage enregistré avec succès.");
        return "redirect:/stages/" + cible.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model m) {
        Stage s = repo.findById(id).orElseThrow();
        m.addAttribute("stage", s);
        if (s.getEtat() == EtatStage.PROPOSE) {
            m.addAttribute("matches", ai.classerEtudiants(s));
            m.addAttribute("etudiants", etudiants.findSansStageEnCours());
        }
        m.addAttribute("iaActive", ai.isConfigured());
        m.addAttribute("iaNom", ai.getProviderLabel());
        m.addAttribute("nav", "stages");
        return "stages/detail";
    }

    @PostMapping("/{id}/affecter")
    public String affecter(@PathVariable Long id, @RequestParam Long etudiantId, RedirectAttributes ra) {
        try {
            service.affecter(id, etudiantId);
            ra.addFlashAttribute("success", "Stage attribué à l'étudiant.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/stages/" + id;
    }

    @PostMapping("/{id}/liberer")
    public String liberer(@PathVariable Long id, RedirectAttributes ra) {
        service.liberer(id);
        ra.addFlashAttribute("success", "Affectation annulée : le stage est de nouveau proposé.");
        return "redirect:/stages/" + id;
    }

    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable Long id, @RequestParam(required = false) Integer note,
                           @RequestParam(required = false) String commentaire, RedirectAttributes ra) {
        if (note != null && (note < 0 || note > 20)) {
            ra.addFlashAttribute("error", "La note doit être comprise entre 0 et 20.");
        } else {
            try {
                service.terminer(id, note, commentaire);
                ra.addFlashAttribute("success", "Stage marqué comme terminé.");
            } catch (IllegalStateException e) {
                ra.addFlashAttribute("error", e.getMessage());
            }
        }
        return "redirect:/stages/" + id;
    }

    @PostMapping("/cloturer-echus")
    public String cloturer(RedirectAttributes ra) {
        int n = service.cloturerStagesEchus();
        ra.addFlashAttribute("success", n + " stage(s) échu(s) clôturé(s) automatiquement.");
        return "redirect:/stages";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        repo.deleteById(id);
        ra.addFlashAttribute("success", "Stage supprimé.");
        return "redirect:/stages";
    }

    @GetMapping("/export.csv")
    public void exportCsv(HttpServletResponse resp) throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=stages.csv");
        PrintWriter w = resp.getWriter();
        w.write('﻿');
        w.println("Sujet;Entreprise;Etudiant;Debut;Fin;Etat;Note");
        for (Stage s : repo.findAll()) {
            w.println(String.join(";",
                    csv(s.getSujet()), csv(s.getEntreprise().getNom()),
                    csv(s.getEtudiant() == null ? "" : s.getEtudiant().getNomComplet()),
                    String.valueOf(s.getDateDebut()), String.valueOf(s.getDateFin()),
                    s.getEtat().getLabel(), s.getNote() == null ? "" : s.getNote().toString()));
        }
    }

    private static String csv(String v) {
        return "\"" + (v == null ? "" : v.replace("\"", "\"\"")) + "\"";
    }
}
