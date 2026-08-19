package com.aflami.controller.api;

import com.aflami.dto.AuthDto.AuthResponse;
import com.aflami.model.Customers;
import com.aflami.repository.CustomersRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for customer profile operations.
 * Exposed under /api/customers/** which is permitAll() in SecurityConfig.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomersRepository customersRepository;

    /**
     * GET /api/customers/{id}
     * Returns customer profile (no password exposed).
     */
    @GetMapping("/{id}")
    public ResponseEntity<AuthResponse> getProfile(@PathVariable Long id) {
        return customersRepository.findById(id)
                .map(customer -> ResponseEntity.ok(toAuthResponse(customer)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /api/customers/{id}
     * Updates customer profile (firstname, lastname, email).
     */
    @PutMapping("/{id}")
    public ResponseEntity<AuthResponse> updateProfile(@PathVariable Long id, @RequestBody Customers updated) {
        return customersRepository.findById(id)
                .map(customer -> {
                    customer.setFirstname(updated.getFirstname());
                    customer.setLastname(updated.getLastname());
                    customer.setEmail(updated.getEmail());
                    Customers saved = customersRepository.save(customer);
                    return ResponseEntity.ok(toAuthResponse(saved));
                })
                .orElse(ResponseEntity.notFound().build());
    }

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
