package com.aflami.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aflami.model.FilmRating;
import com.aflami.model.FilmRatingPk;
import com.aflami.repository.FilmRatingRepository;

/**
 * Cle composite (filmId, customerId) -> pas de AbstractService<T, Long> generique ici.
 */
@Service
public class FilmRatingService {

    @Autowired
    private FilmRatingRepository filmRatingRepository;

    /**
     * Enregistre (ou remplace) la note d'un client pour un film.
     */
    public FilmRating rate(Long filmId, Long customerId, Integer score) {
        FilmRating rating = filmRatingRepository.findByPkFilmIdAndPkCustomerId(filmId, customerId)
                .orElseGet(() -> new FilmRating(new FilmRatingPk(filmId, customerId), null));
        rating.setScore(score);
        return filmRatingRepository.save(rating);
    }

    public List<FilmRating> getRatingsForFilm(Long filmId) {
        return filmRatingRepository.findByPkFilmId(filmId);
    }

    public double getAverageForFilm(Long filmId) {
        return getRatingsForFilm(filmId).stream()
                .mapToInt(FilmRating::getScore)
                .average()
                .orElse(0.0);
    }
}
