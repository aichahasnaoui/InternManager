package com.internmanager.controller;

import com.internmanager.security.OtpFilter;
import com.internmanager.security.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.time.Instant;

@Controller
public class AuthController {

    private final OtpService otp;
    private final ObjectProvider<ClientRegistrationRepository> clients;

    public AuthController(OtpService otp, ObjectProvider<ClientRegistrationRepository> clients) {
        this.otp = otp;
        this.clients = clients;
    }

    @GetMapping("/login")
    public String login(Model m) {
        m.addAttribute("googleActif", clients.getIfAvailable() != null);
        return "login";
    }

    @GetMapping("/verify")
    public String verify(HttpSession s, Authentication auth, Model m) {
        if (Boolean.TRUE.equals(s.getAttribute(OtpFilter.VERIFIED))) return "redirect:/";
        OtpService.State st = otp.etat(s);
        if (st == null) {                       // code expire / absent : on en genere un nouveau
            otp.genererEtEnvoyer(s, auth.getName(), null);
            st = otp.etat(s);
        }
        long restant = Math.max(0, Duration.between(Instant.now(), st.getExpire()).getSeconds());
        long renvoi = Math.max(0, OtpService.DELAI_RENVOI_SEC - Duration.between(st.getDernierEnvoi(), Instant.now()).getSeconds());
        m.addAttribute("emailMasque", masquer(auth.getName()));
        m.addAttribute("secondesRestantes", restant);
        m.addAttribute("secondesRenvoi", renvoi);
        m.addAttribute("essaisRestants", OtpService.MAX_ESSAIS - st.getEssais());
        m.addAttribute("modeDev", !otp.mailActif());
        return "verify";
    }

    @PostMapping("/verify")
    public String valider(@RequestParam String code, HttpServletRequest req, RedirectAttributes ra) {
        HttpSession s = req.getSession();
        switch (otp.verifier(s, code)) {
            case OK -> {
                s.setAttribute(OtpFilter.VERIFIED, Boolean.TRUE);
                return "redirect:/";
            }
            case INCORRECT -> ra.addFlashAttribute("error", "Code incorrect.");
            case EXPIRE, ABSENT -> ra.addFlashAttribute("error", "Code expiré. Un nouveau code a été envoyé.");
            case BLOQUE -> {                    // trop d'essais : on coupe la session
                s.invalidate();
                SecurityContextHolder.clearContext();
                return "redirect:/login?error=locked";
            }
        }
        return "redirect:/verify";
    }

    @PostMapping("/verify/resend")
    public String renvoyer(HttpSession s, Authentication auth, RedirectAttributes ra) {
        if (!otp.peutRenvoyer(otp.etat(s))) {
            ra.addFlashAttribute("error", "Patientez quelques secondes avant de redemander un code.");
        } else {
            otp.genererEtEnvoyer(s, auth.getName(), null);
            ra.addFlashAttribute("success", "Un nouveau code a été envoyé.");
        }
        return "redirect:/verify";
    }

    private static String masquer(String email) {
        int at = email.indexOf('@');
        return at <= 1 ? email : email.charAt(0) + "•••" + email.substring(at);
    }
}
