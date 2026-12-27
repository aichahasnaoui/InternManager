package com.internmanager.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Message volontairement generique : on ne revele pas si l'e-mail existe. */
@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private final LoginAttemptService attempts;

    public LoginFailureHandler(LoginAttemptService attempts) { this.attempts = attempts; }

    @Override
    public void onAuthenticationFailure(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {
        String email = req.getParameter("email");
        attempts.echec(email);
        String cible = attempts.bloque(email) ? "/login?error=locked" : "/login?error";
        res.sendRedirect(req.getContextPath() + cible);
    }
}
