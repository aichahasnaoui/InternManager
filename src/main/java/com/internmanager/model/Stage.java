package com.internmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le sujet est obligatoire")
    private String sujet;

    @Column(length = 1500)
    private String description;

    @NotNull(message = "La date de début est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @NotNull
    private EtatStage etat = EtatStage.PROPOSE;

    /** Note du tuteur (0 à 20), renseignée à la fin du stage. */
    @Min(0) @Max(20)
    private Integer note;

    @Column(length = 1000)
    private String commentaireTuteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    @ManyToOne
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @AssertTrue(message = "La date de fin doit être postérieure à la date de début")
    public boolean isPeriodeValide() {
        return dateDebut == null || dateFin == null || dateFin.isAfter(dateDebut);
    }

    /** Durée en jours. */
    public long getDureeJours() {
        return (dateDebut == null || dateFin == null) ? 0 : ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    /** Avancement (0..100) calculé à partir de la date du jour pour les stages affectés. */
    public int getProgression() {
        if (etat == EtatStage.TERMINE) return 100;
        if (etat == EtatStage.PROPOSE || dateDebut == null || dateFin == null) return 0;
        LocalDate now = LocalDate.now();
        if (now.isBefore(dateDebut)) return 0;
        if (!now.isBefore(dateFin)) return 100;
        return (int) (ChronoUnit.DAYS.between(dateDebut, now) * 100 / Math.max(1, getDureeJours()));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public EtatStage getEtat() { return etat; }
    public void setEtat(EtatStage etat) { this.etat = etat; }
    public Integer getNote() { return note; }
    public void setNote(Integer note) { this.note = note; }
    public String getCommentaireTuteur() { return commentaireTuteur; }
    public void setCommentaireTuteur(String commentaireTuteur) { this.commentaireTuteur = commentaireTuteur; }
    public Entreprise getEntreprise() { return entreprise; }
    public void setEntreprise(Entreprise entreprise) { this.entreprise = entreprise; }
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
}
