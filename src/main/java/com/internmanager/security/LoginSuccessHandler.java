package com.internmanager.security;

import com.internmanager.dao.UtilisateurRepository;
import com.internmanager.model.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Apres une connexion reussie (locale OU Google) : on envoie le code et on redirige vers /verify. */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final OtpService otp;
    private final LoginAttemptService attempts;
    private final UtilisateurRepository repo;

    public LoginSuccessHandler(OtpService otp, LoginAttemptService attempts, UtilisateurRepository repo) {
        this.otp = otp;
        this.attempts = attempts;
        this.repo = repo;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req, HttpServletResponse res, Authentication auth) throws IOException {
        attempts.reussite(auth.getName());
        HttpSession s = req.getSession();
        s.removeAttribute(OtpFilter.VERIFIED);
        Utilisateur u = repo.findByEmailIgnoreCase(auth.getName()).orElse(null);
        otp.genererEtEnvoyer(s, auth.getName(), u != null ? u.getNom() : null);
        res.sendRedirect(req.getContextPath() + "/verify");
    }
}
