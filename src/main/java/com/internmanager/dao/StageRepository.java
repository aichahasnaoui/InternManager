package com.internmanager.dao;

import com.internmanager.model.EtatStage;
import com.internmanager.model.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface StageRepository extends JpaRepository<Stage, Long> {

    List<Stage> findByEtat(EtatStage etat);

    long countByEtat(EtatStage etat);

    List<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    @Query("SELECT s FROM Stage s LEFT JOIN s.etudiant et JOIN s.entreprise en WHERE (:etat IS NULL OR s.etat = :etat) AND " +
           "(:q IS NULL OR :q = '' OR LOWER(s.sujet) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(en.nom) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(et.nom) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(et.prenom) LIKE LOWER(CONCAT('%',:q,'%'))) ORDER BY s.dateDebut DESC")
    List<Stage> search(@Param("etat") EtatStage etat, @Param("q") String q);

    /** Stages affectés dont la date de fin est dépassée : à clôturer. */
    @Query("SELECT s FROM Stage s WHERE s.etat = com.internmanager.model.EtatStage.AFFECTE AND s.dateFin < :today")
    List<Stage> findAClore(@Param("today") LocalDate today);

    /** Stages affectés se terminant bientôt. */
    @Query("SELECT s FROM Stage s WHERE s.etat = com.internmanager.model.EtatStage.AFFECTE AND s.dateFin BETWEEN :from AND :to ORDER BY s.dateFin")
    List<Stage> findFinProche(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT AVG(s.note) FROM Stage s WHERE s.note IS NOT NULL")
    Double moyenneNotes();
}
