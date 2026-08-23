package com.aflami.config;

import com.aflami.entity.User;
import com.aflami.model.Customers;
import com.aflami.repository.CustomersRepository;
import com.aflami.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Charge un utilisateur depuis la table t_user (admin) ou customers (client).
 * Utilise pour l'authentification Spring Security (formulaire Thymeleaf).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomersRepository customersRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Try t_user table first (admin panel)
        if (userRepository.findByUsername(username).isPresent()) {
            User user = userRepository.findByUsername(username).get();
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .authorities(AuthorityUtils.createAuthorityList("ROLE_ADMIN"))
                    .build();
        }

        // 2. Fallback to customers table (by email or firstname as username)
        return customersRepository.findByEmail(username)
                .or(() -> customersRepository.findAll().stream()
                        .filter(c -> c.getFirstname().equalsIgnoreCase(username))
                        .findFirst())
                .map(customer -> org.springframework.security.core.userdetails.User
                        .withUsername(customer.getEmail())
                        .password(customer.getPassword() != null ? customer.getPassword() : "")
                        .authorities(AuthorityUtils.createAuthorityList("ROLE_" + customer.getRole().name()))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + username));
    }
}
