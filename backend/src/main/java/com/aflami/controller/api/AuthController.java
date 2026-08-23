package com.aflami.controller.api;

import com.aflami.dto.AuthDto.AuthResponse;
import com.aflami.dto.AuthDto.LoginRequest;
import com.aflami.dto.AuthDto.RegisterRequest;
import com.aflami.model.Customers;
import com.aflami.model.Customers.Role;
import com.aflami.repository.CustomersRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication (login / register).
 * Exposed under /api/auth/** which is permitAll() in SecurityConfig.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private CustomersRepository customersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * POST /api/auth/login
     * Validates email + password, returns user info (no password).
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return customersRepository.findByEmail(request.getEmail())
                .filter(customer -> passwordEncoder.matches(request.getPassword(), customer.getPassword()))
                .map(customer -> ResponseEntity.ok(toAuthResponse(customer)))
                .orElse(ResponseEntity.status(401).build());
    }

    /**
     * POST /api/auth/register
     * Creates a new Customer with BCrypt-encoded password, role = CUSTOMER.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        if (customersRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().build();
        }

        Customers customer = new Customers();
        customer.setFirstname(request.getFirstname());
        customer.setLastname(request.getLastname());
        customer.setEmail(request.getEmail());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setRole(Role.CUSTOMER);

        Customers saved = customersRepository.save(customer);
        return ResponseEntity.ok(toAuthResponse(saved));
    }

    /**
     * GET /api/auth/me?id={id}
     * Returns current user info by ID.
     */
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(@RequestParam Long id) {
        return customersRepository.findById(id)
                .map(customer -> ResponseEntity.ok(toAuthResponse(customer)))
                .orElse(ResponseEntity.notFound().build());
    }

    /** Convert a Customers entity to an AuthResponse DTO (never expose password) */
    private AuthResponse toAuthResponse(Customers customer) {
        return new AuthResponse(
                customer.getId(),
                customer.getFirstname(),
                customer.getLastname(),
                customer.getEmail(),
                customer.getRole().name()
        );
    }
}
