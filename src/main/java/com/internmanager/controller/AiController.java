package com.internmanager.controller;

import com.internmanager.dao.EntrepriseRepository;
import com.internmanager.dao.StageRepository;
import com.internmanager.service.AiService;
import com.internmanager.model.Stage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/ai")
public class AiController {

    private final AiService ai;
    private final StageRepository stages;
    private final EntrepriseRepository entreprises;

    public AiController(AiService ai, StageRepository stages, EntrepriseRepository entreprises) {
        this.ai = ai;
        this.stages = stages;
        this.entreprises = entreprises;
    }

    @GetMapping
    public String page(Model m) {
        m.addAttribute("iaActive", ai.isConfigured());
        m.addAttribute("iaNom", ai.getProviderLabel());
        m.addAttribute("stages", stages.findAll());
        m.addAttribute("entreprises", entreprises.findAll());
        m.addAttribute("nav", "ai");
        return "ai/assistant";
    }

    private Map<String, Object> out(AiService.Reponse r) {
        return Map.of("texte", r.texte(), "ia", r.ia());
    }

    @PostMapping("/api/sujets")
    @ResponseBody
    public Map<String, Object> sujets(@RequestParam String secteur, @RequestParam String competences,
                                      @RequestParam(defaultValue = "3") int nombre) {
        return out(ai.suggererSujets(secteur, competences, Math.max(1, Math.min(nombre, 6))));
    }

    @PostMapping("/api/email")
    @ResponseBody
    public Map<String, Object> email(@RequestParam Long stageId, @RequestParam String type) {
        Stage s = stages.findById(stageId).orElseThrow();
        return out(ai.genererEmail(s, type));
    }

    @PostMapping("/api/matching/{stageId}")
    @ResponseBody
    public Map<String, Object> matching(@PathVariable Long stageId) {
        Stage s = stages.findById(stageId).orElseThrow();
        return out(ai.analyserMatching(s, ai.classerEtudiants(s)));
    }

    @PostMapping("/api/chat")
    @ResponseBody
    public Map<String, Object> chat(@RequestParam String message) {
        return out(ai.discuter(message));
    }
}
