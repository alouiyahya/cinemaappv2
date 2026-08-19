package com.aflami.dto;

import org.springframework.data.rest.core.config.Projection;

import com.aflami.model.Personne;

/**
 * Projection Spring Data REST : version "allegee" d'une Personne exposee dans l'API,
 * utilisee comme excerptProjection sur PersonneRepository.
 */
@Projection(name = "inlinePersonne", types = { Personne.class })
public interface InlinePersonne {

    Long getId();

    String getNom();

    String getPrenom();

}