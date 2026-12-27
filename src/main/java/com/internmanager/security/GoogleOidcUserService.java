package com.internmanager.security;

import com.internmanager.dao.UtilisateurRepository;
import com.internmanager.model.Utilisateur;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Apres validation du jeton Google (signature, emetteur, audience, nonce) par Spring Security,
 * on verifie que l'e-mail est verifie par Google ET qu'il correspond a un compte autorise.
 */
@Service
public class GoogleOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OidcUserService delegate = new OidcUserService();
    private final UtilisateurRepository repo;

    public GoogleOidcUserService(UtilisateurRepository repo) { this.repo = repo; }

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser google = delegate.loadUser(request);
        String email = google.getEmail();
        if (email == null || !Boolean.TRUE.equals(google.getEmailVerified())) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_non_verifie"));
        }
        Utilisateur u = repo.findByEmailIgnoreCase(email)
                .filter(Utilisateur::isActif)
                .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error("acces_refuse")));
        List<GrantedAuthority> roles = List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()));
        return new DefaultOidcUser(roles, google.getIdToken(), google.getUserInfo(), "email");
    }
}
