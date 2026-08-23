package com.aflami.service;

import com.aflami.model.Customers;
import com.aflami.repository.CustomersRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomersService extends AbstractService<Customers, Long> {

    @Autowired
    private CustomersRepository customersRepository;

    @Override
    protected JpaRepository<Customers, Long> getRepository() {
        return customersRepository;
    }

    /**
     * Inscription client : reutilise le client existant si l'email est deja connu,
     * plutot que de creer un doublon a chaque soumission du formulaire Angular.
     */
    public Customers registerOrGet(Customers customer) {
        return customersRepository.findByEmail(customer.getEmail())
                .orElseGet(() -> customersRepository.save(customer));
    }
}
