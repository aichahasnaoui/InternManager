package com.internmanager.security;

import com.internmanager.dao.UtilisateurRepository;
import com.internmanager.model.Utilisateur;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class LocalUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository repo;
    private final LoginAttemptService attempts;

    public LocalUserDetailsService(UtilisateurRepository repo, LoginAttemptService attempts) {
        this.repo = repo;
        this.attempts = attempts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur u = repo.findByEmailIgnoreCase(email == null ? "" : email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("inconnu"));
        if (u.getMotDePasse() == null) throw new UsernameNotFoundException("compte Google uniquement");
        return User.withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())
                .disabled(!u.isActif())
                .accountLocked(attempts.bloque(u.getEmail()))
                .build();
    }
}
