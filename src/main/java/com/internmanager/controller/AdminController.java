package com.internmanager.controller;

import com.internmanager.dao.UtilisateurRepository;
import com.internmanager.model.Role;
import com.internmanager.model.Utilisateur;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.regex.Pattern;

/** Gestion des comptes autorises (reserve au role ADMIN, voir SecurityConfig). */
@Controller
@RequestMapping("/admin/utilisateurs")
public class AdminController {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;

    public AdminController(UtilisateurRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @GetMapping
    public String liste(Model m) {
        m.addAttribute("utilisateurs", repo.findAll());
        m.addAttribute("roles", Role.values());
        m.addAttribute("nav", "admin");
        return "admin/utilisateurs";
    }

    @PostMapping("/save")
    public String ajouter(@RequestParam String email, @RequestParam String nom, @RequestParam Role role,
                          @RequestParam(required = false) String motDePasse, RedirectAttributes ra) {
        email = email.trim().toLowerCase();
        if (!EMAIL.matcher(email).matches()) {
            ra.addFlashAttribute("error", "Adresse e-mail invalide.");
        } else if (repo.existsByEmailIgnoreCase(email)) {
            ra.addFlashAttribute("error", "Cet utilisateur existe déjà.");
        } else if (motDePasse != null && !motDePasse.isBlank()
                && (motDePasse.length() < 8 || !motDePasse.matches(".*[A-Za-z].*") || !motDePasse.matches(".*\\d.*"))) {
            ra.addFlashAttribute("error", "Mot de passe : 8 caractères minimum, avec au moins une lettre et un chiffre.");
        } else {
            Utilisateur u = new Utilisateur();
            u.setEmail(email);
            u.setNom(nom.trim());
            u.setRole(role);
            if (motDePasse != null && !motDePasse.isBlank()) u.setMotDePasse(encoder.encode(motDePasse));
            repo.save(u);
            ra.addFlashAttribute("success", "Utilisateur ajouté. " +
                    (u.isGoogleSeulement() ? "Il pourra se connecter avec Google." : ""));
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/activer")
    public String basculer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Utilisateur u = repo.findById(id).orElseThrow();
        if (u.getEmail().equalsIgnoreCase(auth.getName())) {
            ra.addFlashAttribute("error", "Vous ne pouvez pas désactiver votre propre compte.");
        } else if (u.isActif() && dernierAdmin(u)) {
            ra.addFlashAttribute("error", "Impossible : c'est le dernier administrateur actif.");
        } else {
            u.setActif(!u.isActif());
            repo.save(u);
            ra.addFlashAttribute("success", u.isActif() ? "Compte activé." : "Compte désactivé.");
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Utilisateur u = repo.findById(id).orElseThrow();
        if (u.getEmail().equalsIgnoreCase(auth.getName())) {
            ra.addFlashAttribute("error", "Vous ne pouvez pas supprimer votre propre compte.");
        } else if (dernierAdmin(u)) {
            ra.addFlashAttribute("error", "Impossible : c'est le dernier administrateur actif.");
        } else {
            repo.delete(u);
            ra.addFlashAttribute("success", "Utilisateur supprimé.");
        }
        return "redirect:/admin/utilisateurs";
    }

    private boolean dernierAdmin(Utilisateur u) {
        return u.getRole() == Role.ADMIN && u.isActif() && repo.countByRoleAndActifTrue(Role.ADMIN) <= 1;
    }
}
