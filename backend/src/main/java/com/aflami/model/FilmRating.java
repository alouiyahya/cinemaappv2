package com.aflami.model;

import javax.persistence.Entity;
import javax.persistence.EmbeddedId;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Note (rating) donnee par un client (customer) a un film.
 * Cle primaire composite : (filmId, customerId) via FilmRatingPk.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FilmRating {

    @EmbeddedId
    private FilmRatingPk pk;

    private Integer score;

}
