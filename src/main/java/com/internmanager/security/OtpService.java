package com.internmanager.security;

import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

/**
 * Code de verification a 6 chiffres (2e facteur) :
 *  - genere avec SecureRandom, jamais stocke en clair (hash SHA-256 + sel)
 *  - valable 5 minutes, 3 essais maximum, renvoi possible toutes les 30 secondes
 */
@Service
public class OtpService {

    public enum Resultat { OK, INCORRECT, EXPIRE, BLOQUE, ABSENT }

    public static final String ATTR = "OTP_STATE";
    public static final int VALIDITE_SEC = 300;
    public static final int MAX_ESSAIS = 3;
    public static final int DELAI_RENVOI_SEC = 30;

    public static class State implements Serializable {
        byte[] sel; byte[] hash; Instant expire; Instant dernierEnvoi; int essais; String email;
        public Instant getExpire() { return expire; }
        public Instant getDernierEnvoi() { return dernierEnvoi; }
        public int getEssais() { return essais; }
        public String getEmail() { return email; }
    }

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final SecureRandom random = new SecureRandom();
    private final ObjectProvider<JavaMailSender> mail;
    @Value("${spring.mail.username:}") private String expediteur;
    /** true (defaut, developpement) : sans SMTP, le code est ecrit dans la console. En production : false. */
    @Value("${app.otp.dev-log:true}") private boolean devLog;

    public OtpService(ObjectProvider<JavaMailSender> mail) { this.mail = mail; }

    public boolean mailActif() { return mail.getIfAvailable() != null; }

    public State etat(HttpSession s) { return (State) s.getAttribute(ATTR); }

    public boolean peutRenvoyer(State st) {
        return st == null || Duration.between(st.dernierEnvoi, Instant.now()).getSeconds() >= DELAI_RENVOI_SEC;
    }

    /** Genere un nouveau code, le stocke (hash) en session et l'envoie. Retourne true si envoye par e-mail. */
    public boolean genererEtEnvoyer(HttpSession s, String email, String nom) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        State st = new State();
        st.sel = new byte[16];
        random.nextBytes(st.sel);
        st.hash = hacher(st.sel, code);
        st.expire = Instant.now().plusSeconds(VALIDITE_SEC);
        st.dernierEnvoi = Instant.now();
        st.essais = 0;
        st.email = email;
        s.setAttribute(ATTR, st);

        JavaMailSender sender = mail.getIfAvailable();
        if (sender == null) {
            if (devLog) {
                log.warn("\n==================== [MODE DEV] ====================\n" +
                         " Code de verification pour {} : {}\n" +
                         " (configurez spring.mail.* pour l'envoyer par e-mail)\n" +
                         "====================================================", email, code);
            } else {
                log.error("SMTP non configure : le code de verification de {} n'a PAS ete envoye.", email);
            }
            return false;
        }
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            if (expediteur != null && !expediteur.isBlank()) m.setFrom(expediteur);
            m.setTo(email);
            m.setSubject("Votre code de vérification InternManager");
            m.setText("Bonjour " + (nom == null ? "" : nom) + ",\n\nVotre code de vérification est : " + code +
                    "\n\nIl est valable " + (VALIDITE_SEC / 60) + " minutes. Ne le communiquez à personne.\n" +
                    "Si vous n'êtes pas à l'origine de cette connexion, ignorez ce message.\n\nInternManager");
            sender.send(m);
            return true;
        } catch (Exception e) {
            log.error("Echec d'envoi du code a {} : {}", email, e.getMessage());
            return false;
        }
    }

    public Resultat verifier(HttpSession s, String saisie) {
        State st = etat(s);
        if (st == null) return Resultat.ABSENT;
        if (Instant.now().isAfter(st.expire)) { s.removeAttribute(ATTR); return Resultat.EXPIRE; }
        if (st.essais >= MAX_ESSAIS) return Resultat.BLOQUE;

        String code = saisie == null ? "" : saisie.trim();
        boolean ok = code.matches("\\d{6}") && MessageDigest.isEqual(st.hash, hacher(st.sel, code));
        if (ok) { s.removeAttribute(ATTR); return Resultat.OK; }
        st.essais++;
        s.setAttribute(ATTR, st);
        return st.essais >= MAX_ESSAIS ? Resultat.BLOQUE : Resultat.INCORRECT;
    }

    private static byte[] hacher(byte[] sel, String code) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(sel);
            return md.digest(code.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
