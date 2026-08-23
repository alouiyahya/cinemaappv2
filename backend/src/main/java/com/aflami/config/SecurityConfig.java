package com.aflami.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.LinkedHashMap;

/**
 * Configuration de securite :
 * - /admin/**            -> espace Thymeleaf, necessite un login avec ROLE_ADMIN
 * - /api/**  (GET)        -> lecture publique, consommee par Angular (catalogue, seances...)
 * - /api/customers (POST) -> inscription client, publique
 * - /api/films/{id}/ratings (POST) -> notation client, publique
 * - /api/** (POST/PUT/DELETE, le reste) -> reserve a ROLE_ADMIN
 * - le reste             -> accessible librement (login, css/js, webjars...)
 *
 * L'API est CSRF-exempt car elle n'est pas pilotee par un formulaire de session
 * (Angular n'a pas de session/cookie de connexion) ; les ecritures d'admin sur l'API
 * restent protegees par l'authentification (ROLE_ADMIN), la gestion d'admin passant
 * normalement par les formulaires Thymeleaf (proteges par CSRF, cf. /admin/**).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        auth.authenticationProvider(provider);
    }

    /**
     * Un appel /api/** non authentifie doit recevoir un 401 JSON (pour Angular),
     * pas une redirection HTML vers /login : ce login n'a de sens que pour l'espace admin.
     * On construit explicitement le point d'entree par defaut (redirection vers /login)
     * pour ne pas perdre le comportement normal de formLogin() sur /admin/**.
     */
    private AuthenticationEntryPoint entryPoint() {
        LinkedHashMap<RequestMatcher, AuthenticationEntryPoint> mapping = new LinkedHashMap<>();
        mapping.put(new AntPathRequestMatcher("/api/**"), new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));
        DelegatingAuthenticationEntryPoint delegate = new DelegatingAuthenticationEntryPoint(mapping);
        delegate.setDefaultEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"));
        return delegate;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors()
            .and()
            .csrf().ignoringAntMatchers("/api/**")
            .and()
            .exceptionHandling()
                .authenticationEntryPoint(entryPoint())
            .and()
            .authorizeRequests()
                // ressources statiques et webjars (css/js/bootstrap/adminLTE) + medias uploades
                .antMatchers("/webjars/**", "/static/**", "/css/**", "/js/**", "/images/**", "/uploads/**").permitAll()
                // pages publiques Thymeleaf : connexion admin, inscription (si ajoutee plus tard)
                .antMatchers("/login", "/register").permitAll()
                // authentification client (login/register/me) : publique, pas de session cote Angular
                .antMatchers("/api/auth/**").permitAll()
                // inscription et mise a jour de profil client : publiques (pas d'auth client dans ce projet)
                .antMatchers(HttpMethod.POST, "/api/customers").permitAll()
                .antMatchers(HttpMethod.PUT, "/api/customers/**").permitAll()
                // notation de films (ancien et nouveau chemin) : publique
                .antMatchers(HttpMethod.POST, "/api/films/*/ratings").permitAll()
                .antMatchers("/api/filmRatings/**").permitAll()
                // API publique : toute la lecture (catalogue, details, seances...) pour Angular
                .antMatchers(HttpMethod.GET, "/api/**").permitAll()
                // API restante (creation/modification/suppression) : reservee a l'admin
                .antMatchers("/api/**").hasRole("ADMIN")
                // tout ce qui est /admin/** demande d'etre connecte EN TANT QU'ADMIN
                // (authenticated() seul laisserait un client ROLE_CUSTOMER entrer dans le back-office)
                .antMatchers("/admin/**").hasRole("ADMIN")
                // le reste (actuator, etc.) reste accessible pour le dev
                .anyRequest().permitAll()
            .and()
            .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/admin", true)
                .permitAll()
            .and()
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll();
    }
}
