package com.internmanager.controller;

import com.internmanager.dao.EntrepriseRepository;
import com.internmanager.dao.StageRepository;
import com.internmanager.model.Entreprise;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entreprises")
public class EntrepriseController {

    private final EntrepriseRepository repo;
    private final StageRepository stages;

    public EntrepriseController(EntrepriseRepository repo, StageRepository stages) {
        this.repo = repo;
        this.stages = stages;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model m) {
        m.addAttribute("entreprises", q == null || q.isBlank() ? repo.findAll() : repo.search(q.trim()));
        m.addAttribute("q", q);
        m.addAttribute("nav", "entreprises");
        return "entreprises/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model m) {
        m.addAttribute("entreprise", new Entreprise());
        m.addAttribute("nav", "entreprises");
        return "entreprises/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model m) {
        m.addAttribute("entreprise", repo.findById(id).orElseThrow());
        m.addAttribute("nav", "entreprises");
        return "entreprises/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model m) {
        m.addAttribute("entreprise", repo.findById(id).orElseThrow());
        m.addAttribute("stages", stages.findByEntrepriseId(id));
        m.addAttribute("nav", "entreprises");
        return "entreprises/detail";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Entreprise entreprise, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("nav", "entreprises");
            return "entreprises/form";
        }
        repo.save(entreprise);
        ra.addFlashAttribute("success", "Entreprise enregistrée avec succès.");
        return "redirect:/entreprises";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        if (!stages.findByEntrepriseId(id).isEmpty()) {
            ra.addFlashAttribute("error", "Suppression impossible : cette entreprise possède des stages.");
        } else {
            repo.deleteById(id);
            ra.addFlashAttribute("success", "Entreprise supprimée.");
        }
        return "redirect:/entreprises";
    }
}
