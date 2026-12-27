package com.internmanager.controller;

import com.internmanager.dao.UtilisateurRepository;
import com.internmanager.model.Utilisateur;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Rend l'utilisateur connecte disponible dans toutes les pages JSP. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final UtilisateurRepository repo;

    public GlobalModelAdvice(UtilisateurRepository repo) { this.repo = repo; }

    @ModelAttribute
    public void utilisateurCourant(Authentication auth, Model m) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) return;
        Utilisateur u = repo.findByEmailIgnoreCase(auth.getName()).orElse(null);
        m.addAttribute("userEmail", auth.getName());
        m.addAttribute("userNom", u != null && u.getNom() != null && !u.getNom().isBlank() ? u.getNom() : auth.getName());
        m.addAttribute("userInitiale", u != null ? u.getInitiales() : auth.getName().substring(0, 1).toUpperCase());
        m.addAttribute("userRole", u != null ? u.getRole().getLabel() : "");
        m.addAttribute("isAdmin", auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }
}
