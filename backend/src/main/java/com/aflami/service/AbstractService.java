package com.aflami.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.aflami.exception.ResourceNotFoundException;
import com.aflami.model.AbstractModel;

import java.io.Serializable;
import java.util.List;

public abstract class AbstractService<T extends AbstractModel<Long>, Long extends Serializable> {

    private static final int PAGE_SIZE = 5;
    protected abstract JpaRepository<T, Long> getRepository();

    public Page<T> getList(Integer pageNumber) {
        PageRequest pageRequest =
                PageRequest.of(pageNumber - 1, PAGE_SIZE, Sort.Direction.ASC, "id");

        return getRepository().findAll(pageRequest);
    }

    public T save(T entity) {
        return getRepository().save(entity);
    }

    public T get(Long id) {
        return getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ressource introuvable (id=" + id + ")"));
    }

    /**
     * Supprime l'entite. Une contrainte d'integrite (entite encore referencee ailleurs)
     * n'est pas absorbee ici : elle remonte pour que l'appelant puisse afficher
     * un message adapte au contexte (ex: "ce genre est encore utilise par des films").
     */
    public void delete(Long id) {
        if (!getRepository().existsById(id)) {
            throw new ResourceNotFoundException("Ressource introuvable (id=" + id + ")");
        }
        getRepository().deleteById(id);
    }

    public T update(T entity) {
        if (entity.getId() == null || !getRepository().existsById(entity.getId())) {
            throw new ResourceNotFoundException("Ressource introuvable (id=" + entity.getId() + ")");
        }
        return getRepository().save(entity);
    }

    public List<T> getListAll() {
        return getRepository().findAll();
    }

}