package com.aflami.service;

import java.util.List;

import com.aflami.model.Personne;
import com.aflami.model.Personne.TypePersonne;
import com.aflami.repository.PersonneRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class PersonneService extends AbstractService<Personne, Long> {

    @Autowired
    private PersonneRepository personneRepository;

    @Override
    protected JpaRepository<Personne, Long> getRepository() {
        return personneRepository;
    }

    public List<Personne> getByIds(List<Long> ids) {
        return personneRepository.findAllById(ids);
    }

    public List<Personne> getByType(TypePersonne typePersonne) {
        return personneRepository.findAll().stream()
                .filter(p -> p.getTypePersonne() == typePersonne)
                .collect(java.util.stream.Collectors.toList());
    }

}
