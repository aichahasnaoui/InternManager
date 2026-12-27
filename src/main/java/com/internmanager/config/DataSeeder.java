package com.internmanager.config;

import com.internmanager.dao.*;
import com.internmanager.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Jeu de donnees de demonstration (insere uniquement si la base est vide). */
@Component
public class DataSeeder implements CommandLineRunner {

    @Value("${app.seed-demo:true}") private boolean seedDemo;

    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    public DataSeeder(EtudiantRepository etudiants, EntrepriseRepository entreprises, StageRepository stages) {
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.stages = stages;
    }

    @Override
    public void run(String... args) {
        if (!seedDemo || etudiants.count() > 0) return;

        Etudiant a = etu("20240001", "Ben Salah", "Yasmine", "yasmine.bensalah@univ.tn", "Génie Logiciel", "Java, Spring, SQL, Angular");
        Etudiant b = etu("20240002", "Trabelsi", "Mehdi", "mehdi.trabelsi@univ.tn", "Data Science", "Python, Machine Learning, SQL, Power BI");
        Etudiant c = etu("20240003", "Gharbi", "Sarra", "sarra.gharbi@univ.tn", "Réseaux et Sécurité", "Cybersécurité, Linux, Réseaux, Docker");
        Etudiant d = etu("20240004", "Jlassi", "Amine", "amine.jlassi@univ.tn", "Génie Logiciel", "React, Node, JavaScript, MongoDB");
        Etudiant e = etu("20240005", "Mansour", "Ines", "ines.mansour@univ.tn", "Informatique de Gestion", "ERP, SQL, Excel, Gestion de projet");
        etudiants.saveAll(java.util.List.of(a, b, c, d, e));

        Entreprise e1 = ent("TechNova", "Technopole El Ghazala, Ariana", "Développement logiciel", "rh@technova.tn");
        Entreprise e2 = ent("DataWave", "Lac 2, Tunis", "Data & Intelligence artificielle", "stages@datawave.tn");
        Entreprise e3 = ent("SecuriNet", "Centre Urbain Nord, Tunis", "Cybersécurité", "contact@securinet.tn");
        Entreprise e4 = ent("BankFlow", "Sfax Centre", "Banque & Finance", "rh@bankflow.tn");
        entreprises.saveAll(java.util.List.of(e1, e2, e3, e4));

        LocalDate today = LocalDate.now();
        stages.save(stage("Développement d'une plateforme de gestion de commandes avec Spring Boot", "API REST, Spring Data JPA et interface Angular.",
                today.minusDays(40), today.plusDays(80), EtatStage.AFFECTE, e1, a));
        stages.save(stage("Modèle prédictif de churn client", "Collecte de données, Python, scikit-learn et tableau de bord Power BI.",
                today.minusDays(20), today.plusDays(100), EtatStage.AFFECTE, e2, b));
        Stage fini = stage("Audit de sécurité d'une application web", "Tests d'intrusion, OWASP Top 10 et rapport de remédiation.",
                today.minusDays(150), today.minusDays(10), EtatStage.TERMINE, e3, c);
        fini.setNote(17);
        fini.setCommentaireTuteur("Excellent travail, autonome et rigoureux.");
        stages.save(fini);
        stages.save(stage("Application web React de suivi de portefeuille", "Front React, back Node.js et base MongoDB.",
                today.plusDays(15), today.plusDays(135), EtatStage.PROPOSE, e1, null));
        stages.save(stage("Mise en place d'un entrepôt de données et BI", "ETL, modélisation en étoile et dashboards.",
                today.plusDays(30), today.plusDays(150), EtatStage.PROPOSE, e4, null));
        stages.save(stage("Supervision réseau avec Docker et Linux", "Déploiement d'une stack de monitoring et alerting.",
                today.plusDays(10), today.plusDays(130), EtatStage.PROPOSE, e3, null));
    }

    private Etudiant etu(String num, String nom, String prenom, String mail, String filiere, String comp) {
        Etudiant x = new Etudiant();
        x.setNumInscription(num); x.setNom(nom); x.setPrenom(prenom);
        x.setEmail(mail); x.setFiliere(filiere); x.setCompetences(comp);
        return x;
    }

    private Entreprise ent(String nom, String adresse, String secteur, String mail) {
        Entreprise x = new Entreprise();
        x.setNom(nom); x.setAdresse(adresse); x.setSecteur(secteur); x.setContactEmail(mail);
        return x;
    }

    private Stage stage(String sujet, String desc, LocalDate d1, LocalDate d2, EtatStage etat, Entreprise ent, Etudiant etu) {
        Stage s = new Stage();
        s.setSujet(sujet); s.setDescription(desc); s.setDateDebut(d1); s.setDateFin(d2);
        s.setEtat(etat); s.setEntreprise(ent); s.setEtudiant(etu);
        return s;
    }
}
