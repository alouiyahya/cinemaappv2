package com.aflami.controller.api;

import javax.validation.Valid;

import com.aflami.model.Customers;
import com.aflami.service.CustomersService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Inscription client minimale pour Angular (pas d'authentification client dans ce projet :
 * on identifie juste le client pour lui permettre de noter un film). Cf. limitations dans
 * le rapport final : il n'y a pas de vrai login/session client, seulement un identifiant
 * client cree ou retrouve par email.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {

    @Autowired
    private CustomersService customersService;

    @PostMapping
    public ResponseEntity<Customers> register(@Valid @RequestBody Customers customer) {
        Customers saved = customersService.registerOrGet(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
