package com.aflami.dto;

import org.springframework.data.rest.core.config.Projection;

import com.aflami.model.Film;

/**
 * Projection Spring Data REST : version "allegee" d'un Film exposee dans l'API,
 * utilisee comme excerptProjection sur FilmRepository.
 */
@Projection(name = "inlineFilm", types = { Film.class })
public interface InlineFilm {

    Long getId();

    String getTitre();

    int getDuree();

    int getAnnee();

}