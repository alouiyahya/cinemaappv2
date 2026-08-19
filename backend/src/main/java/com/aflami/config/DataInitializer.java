package com.aflami.config;

import com.aflami.entity.User;
import com.aflami.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cree un compte admin par defaut (admin / admin123) au premier demarrage,
 * si la table t_user est vide. Pratique pour ne pas se retrouver bloque
 * sans aucun compte pour se connecter a l'espace /admin.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@aflami.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
            System.out.println(">>> Compte admin par defaut cree : admin / admin123");
        }
    }
}
