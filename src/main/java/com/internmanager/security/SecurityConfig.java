package com.internmanager.security;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           LoginSuccessHandler succes,
                                           LoginFailureHandler echec,
                                           GoogleOidcUserService googleUsers,
                                           ObjectProvider<ClientRegistrationRepository> clients) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                // Rendu des JSP (forward interne) et pages d'erreur : la requete d'origine a deja ete controlee
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/css/**", "/login", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .csrf(c -> c.ignoringRequestMatchers("/error"))
            .exceptionHandling(e -> e.accessDeniedHandler((req, res, ex) -> {
                if (ex instanceof CsrfException && "/login".equals(req.getServletPath())) {
                    res.sendRedirect(req.getContextPath() + "/login?csrf");
                } else {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN);
                }
            }))
            .formLogin(f -> f
                .loginPage("/login").loginProcessingUrl("/login")
                .usernameParameter("email").passwordParameter("password")
                .successHandler(succes).failureHandler(echec)
                // Autorise explicitement la page et le POST traités par le filtre de connexion.
                .permitAll())
            .logout(l -> l
                .logoutUrl("/logout").logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .addFilterBefore(new OtpFilter(), AuthorizationFilter.class)
            .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
            .headers(h -> h
                .frameOptions(fo -> fo.deny())
                .referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN)));

        if (clients.getIfAvailable() != null) {   // Google active seulement si GOOGLE_CLIENT_ID est defini
            http.oauth2Login(o -> o
                .loginPage("/login")
                .userInfoEndpoint(u -> u.oidcUserService(googleUsers))
                .successHandler(succes)
                .failureUrl("/login?error=google"));
        }
        return http.build();
    }
}
