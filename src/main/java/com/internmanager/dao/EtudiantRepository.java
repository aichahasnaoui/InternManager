package com.internmanager.dao;

import com.internmanager.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByNumInscription(String numInscription);

    @Query("SELECT e FROM Etudiant e WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(e.prenom) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(e.numInscription) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(e.email) LIKE LOWER(CONCAT('%',:q,'%'))")
    List<Etudiant> search(@Param("q") String q);

    /** Etudiants qui n'ont aucun stage affecté (non terminé). */
    @Query("SELECT e FROM Etudiant e WHERE NOT EXISTS (SELECT s FROM Stage s WHERE s.etudiant = e AND s.etat = com.internmanager.model.EtatStage.AFFECTE)")
    List<Etudiant> findSansStageEnCours();
}
