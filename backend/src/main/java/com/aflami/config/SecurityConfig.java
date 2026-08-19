package com.aflami.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration de securite :
 * - /api/**       -> ouvert, pas d'authentification (consomme par Angular)
 * - /admin/**     -> proteges, necessite un login (formulaire, espace admin Thymeleaf)
 * - le reste      -> accessible librement (login, css/js, webjars...)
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

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors()
            .and()
            // l'API est stateless et consommee par Angular : pas besoin de CSRF dessus
            .csrf().ignoringAntMatchers("/api/**")
            .and()
            .authorizeRequests()
                // API REST (Angular) : totalement ouverte, pas d'authentification
                .antMatchers("/api/**").permitAll()
                // ressources statiques et webjars (css/js/bootstrap/adminLTE)
                .antMatchers("/webjars/**", "/static/**", "/css/**", "/js/**", "/images/**").permitAll()
                // page de login et register accessibles sans etre connecte
                .antMatchers("/login", "/register").permitAll()
                // tout ce qui est /admin/** demande d'etre connecte
                .antMatchers("/admin/**").authenticated()
                // le reste (actuator, h2-console, etc.) reste accessible pour le dev
                .anyRequest().permitAll()
            .and()
            .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/admin/films", true)
                .permitAll()
            .and()
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll();
    }
}
