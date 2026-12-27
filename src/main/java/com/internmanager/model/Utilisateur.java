package com.internmanager.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Compte autorise a utiliser l'application (connexion locale et/ou Google). */
@Entity
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 190)
    private String email;

    private String nom;

    /** Hash BCrypt. Null = compte utilisable uniquement avec Google. */
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.RESPONSABLE;

    private boolean actif = true;

    private LocalDateTime creeLe = LocalDateTime.now();

    public String getInitiales() {
        String n = (nom == null || nom.isBlank()) ? email : nom;
        return n.substring(0, 1).toUpperCase();
    }

    public boolean isGoogleSeulement() { return motDePasse == null; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public LocalDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(LocalDateTime creeLe) { this.creeLe = creeLe; }
}
