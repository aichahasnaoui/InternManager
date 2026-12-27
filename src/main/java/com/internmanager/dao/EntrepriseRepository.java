package com.internmanager.dao;

import com.internmanager.model.Entreprise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    @Query("SELECT e FROM Entreprise e WHERE LOWER(e.nom) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(e.secteur) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(e.adresse) LIKE LOWER(CONCAT('%',:q,'%'))")
    List<Entreprise> search(@Param("q") String q);

    @Query("SELECT e.secteur, COUNT(e) FROM Entreprise e GROUP BY e.secteur")
    List<Object[]> countBySecteur();
}
