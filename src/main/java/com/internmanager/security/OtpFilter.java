package com.internmanager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Tant que le code de verification n'est pas valide, un utilisateur connecte ne peut acceder a rien d'autre que /verify. */
public class OtpFilter extends OncePerRequestFilter {

    public static final String VERIFIED = "OTP_VERIFIED";

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        boolean connecte = a != null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken);
        if (connecte && !verifie(req.getSession(false)) && !libre(req)) {
            res.sendRedirect(req.getContextPath() + "/verify");
            return;
        }
        chain.doFilter(req, res);
    }

    private boolean verifie(HttpSession s) {
        return s != null && Boolean.TRUE.equals(s.getAttribute(VERIFIED));
    }

    private boolean libre(HttpServletRequest req) {
        String p = req.getRequestURI().substring(req.getContextPath().length());
        return p.startsWith("/verify") || p.startsWith("/logout") || p.startsWith("/css/")
                || p.startsWith("/login") || p.startsWith("/oauth2") || p.startsWith("/error");
    }
}
