package com.internmanager.controller;

import com.internmanager.dao.EtudiantRepository;
import com.internmanager.dao.StageRepository;
import com.internmanager.model.Etudiant;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    private final EtudiantRepository repo;
    private final StageRepository stages;

    public EtudiantController(EtudiantRepository repo, StageRepository stages) {
        this.repo = repo;
        this.stages = stages;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model m) {
        m.addAttribute("etudiants", q == null || q.isBlank() ? repo.findAll() : repo.search(q.trim()));
        m.addAttribute("q", q);
        m.addAttribute("nav", "etudiants");
        return "etudiants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model m) {
        m.addAttribute("etudiant", new Etudiant());
        m.addAttribute("nav", "etudiants");
        return "etudiants/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model m) {
        m.addAttribute("etudiant", repo.findById(id).orElseThrow());
        m.addAttribute("nav", "etudiants");
        return "etudiants/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model m) {
        m.addAttribute("etudiant", repo.findById(id).orElseThrow());
        m.addAttribute("stages", stages.findByEtudiantId(id));
        m.addAttribute("nav", "etudiants");
        return "etudiants/detail";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Etudiant etudiant, BindingResult br, Model m, RedirectAttributes ra) {
        boolean doublon = etudiant.getId() == null
                ? repo.existsByNumInscription(etudiant.getNumInscription())
                : repo.findAll().stream().anyMatch(e -> e.getNumInscription().equals(etudiant.getNumInscription())
                        && !e.getId().equals(etudiant.getId()));
        if (doublon) br.rejectValue("numInscription", "dup", "Ce numéro d'inscription existe déjà");
        if (br.hasErrors()) {
            m.addAttribute("nav", "etudiants");
            return "etudiants/form";
        }
        repo.save(etudiant);
        ra.addFlashAttribute("success", "Étudiant enregistré avec succès.");
        return "redirect:/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        if (!stages.findByEtudiantId(id).isEmpty()) {
            ra.addFlashAttribute("error", "Suppression impossible : cet étudiant est lié à des stages.");
        } else {
            repo.deleteById(id);
            ra.addFlashAttribute("success", "Étudiant supprimé.");
        }
        return "redirect:/etudiants";
    }
}
