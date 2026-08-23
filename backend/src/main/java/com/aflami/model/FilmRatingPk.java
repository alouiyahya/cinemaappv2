package com.aflami.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cle primaire composite pour FilmRating : (film_id, customer_id).
 */
@Embeddable
@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class FilmRatingPk implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "film_id")
    private Long filmId;

    @Column(name = "customer_id")
    private Long customerId;

}
