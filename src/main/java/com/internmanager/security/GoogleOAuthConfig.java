package com.internmanager.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;

/** Active la connexion Google uniquement si GOOGLE_CLIENT_ID est renseigne. */
@Configuration
public class GoogleOAuthConfig {

    @Bean
    @ConditionalOnExpression("'${google.client-id:}' != ''")
    public ClientRegistrationRepository googleClientRegistrations(
            @Value("${google.client-id}") String clientId,
            @Value("${google.client-secret:}") String clientSecret) {
        return new InMemoryClientRegistrationRepository(
                CommonOAuth2Provider.GOOGLE.getBuilder("google")
                        .clientId(clientId)
                        .clientSecret(clientSecret)
                        .scope("openid", "profile", "email")
                        .build());
    }
}
