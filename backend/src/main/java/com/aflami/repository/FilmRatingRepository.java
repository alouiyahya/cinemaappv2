package com.aflami.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.aflami.model.FilmRating;
import com.aflami.model.FilmRatingPk;

/**
 * Notes (ratings) laissees par les clients sur les films.
 * Non exposee via l'API generique : consultee uniquement via RatingApiController.
 */
@Repository
public interface FilmRatingRepository extends CrudRepository<FilmRating, FilmRatingPk>{

    /**
     * Recherche toutes les notes pour un film donne.
     *
     * @param filmId identifiant du film
     * @return la liste des notes trouvees
     */
    List<FilmRating> findByPkFilmId(Long filmId);

    /**
     * Recherche la note d'un client precis pour un film precis.
     * @param filmId identifiant du film
     * @param customerId identifiant du client
     * @return la note si elle existe
     */
    Optional<FilmRating> findByPkFilmIdAndPkCustomerId(Long filmId, Long customerId);
}
