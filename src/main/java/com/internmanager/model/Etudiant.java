package com.internmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le numéro d'inscription est obligatoire")
    @Column(unique = true, nullable = false)
    private String numInscription;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "L'e-mail est obligatoire")
    @Email(message = "E-mail invalide")
    private String email;

    private String filiere;

    /** Compétences séparées par des virgules (ex: Java, Spring, SQL) - utilisées par le matching IA. */
    @Column(length = 500)
    private String competences;

    @OneToMany(mappedBy = "etudiant")
    private List<Stage> stages = new ArrayList<>();

    public String getNomComplet() { return prenom + " " + nom; }

    public String getInitiales() {
        String p = prenom == null || prenom.isEmpty() ? "?" : prenom.substring(0, 1);
        String n = nom == null || nom.isEmpty() ? "" : nom.substring(0, 1);
        return (p + n).toUpperCase();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumInscription() { return numInscription; }
    public void setNumInscription(String numInscription) { this.numInscription = numInscription; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getCompetences() { return competences; }
    public void setCompetences(String competences) { this.competences = competences; }
    public List<Stage> getStages() { return stages; }
    public void setStages(List<Stage> stages) { this.stages = stages; }
}
