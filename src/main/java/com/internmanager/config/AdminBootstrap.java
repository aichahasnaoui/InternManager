package com.internmanager.config;

import com.internmanager.dao.UtilisateurRepository;
import com.internmanager.model.Role;
import com.internmanager.model.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Cree le premier administrateur si la table des utilisateurs est vide. */
@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;
    @Value("${app.admin-email}") private String email;
    @Value("${app.admin-password:}") private String motDePasse;

    public AdminBootstrap(UtilisateurRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        boolean genere = motDePasse == null || motDePasse.isBlank();
        String mdp = genere ? aleatoire(14) : motDePasse;

        Utilisateur u = new Utilisateur();
        u.setEmail(email.trim().toLowerCase());
        u.setNom("Administrateur");
        u.setRole(Role.ADMIN);
        u.setMotDePasse(encoder.encode(mdp));
        repo.save(u);

        System.out.println("\n=========================================================");
        System.out.println(" PREMIER ADMINISTRATEUR CREE");
        System.out.println("   E-mail       : " + u.getEmail());
        if (genere) System.out.println("   Mot de passe : " + mdp + "   (a noter, affiche une seule fois)");
        System.out.println("=========================================================\n");
    }

    private static String aleatoire(int n) {
        String a = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(a.charAt(r.nextInt(a.length())));
        return sb.toString();
    }
}
