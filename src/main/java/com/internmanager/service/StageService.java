package com.internmanager.service;

import com.internmanager.dao.EtudiantRepository;
import com.internmanager.dao.StageRepository;
import com.internmanager.model.EtatStage;
import com.internmanager.model.Etudiant;
import com.internmanager.model.Stage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class StageService {

    private final StageRepository stages;
    private final EtudiantRepository etudiants;

    public StageService(StageRepository stages, EtudiantRepository etudiants) {
        this.stages = stages;
        this.etudiants = etudiants;
    }

    /** Attribue un stage à un étudiant (règle : un seul stage en cours par étudiant). */
    public void affecter(Long stageId, Long etudiantId) {
        Stage stage = stages.findById(stageId).orElseThrow();
        Etudiant etu = etudiants.findById(etudiantId).orElseThrow();
        if (stage.getEtat() == EtatStage.TERMINE) {
            throw new IllegalStateException("Ce stage est déjà terminé.");
        }
        boolean dejaAffecte = stages.findByEtudiantId(etudiantId).stream()
                .anyMatch(s -> s.getEtat() == EtatStage.AFFECTE && !s.getId().equals(stageId));
        if (dejaAffecte) {
            throw new IllegalStateException(etu.getNomComplet() + " a déjà un stage en cours.");
        }
        stage.setEtudiant(etu);
        stage.setEtat(EtatStage.AFFECTE);
    }

    public void liberer(Long stageId) {
        Stage stage = stages.findById(stageId).orElseThrow();
        if (stage.getEtat() == EtatStage.AFFECTE) {
            stage.setEtudiant(null);
            stage.setEtat(EtatStage.PROPOSE);
        }
    }

    public void terminer(Long stageId, Integer note, String commentaire) {
        Stage stage = stages.findById(stageId).orElseThrow();
        if (stage.getEtudiant() == null) {
            throw new IllegalStateException("Impossible de terminer un stage non affecté.");
        }
        stage.setEtat(EtatStage.TERMINE);
        stage.setNote(note);
        stage.setCommentaireTuteur(commentaire);
    }

    /** Clôture automatiquement tous les stages affectés dont la date de fin est dépassée. */
    public int cloturerStagesEchus() {
        List<Stage> echus = stages.findAClore(LocalDate.now());
        echus.forEach(s -> s.setEtat(EtatStage.TERMINE));
        return echus.size();
    }
}
