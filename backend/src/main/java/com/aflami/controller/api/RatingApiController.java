package com.aflami.controller.api;

import javax.validation.Valid;

import com.aflami.dto.RatingRequest;
import com.aflami.dto.RatingSummary;
import com.aflami.model.FilmRating;
import com.aflami.service.FilmRatingService;
import com.aflami.service.FilmService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Notation client d'un film (utilise le modele FilmRating existant).
 * GET est public (afficher la moyenne), POST est public (pas d'authentification
 * client dans ce projet, cf. limitations) mais reste rattache a un customerId reel.
 */
@RestController
@RequestMapping("/api/films/{filmId}/ratings")
public class RatingApiController {

    @Autowired
    private FilmRatingService filmRatingService;

    @Autowired
    private FilmService filmService;

    @GetMapping
    public RatingSummary getRatings(@PathVariable Long filmId) {
        filmService.get(filmId); // 404 si le film n'existe pas
        var ratings = filmRatingService.getRatingsForFilm(filmId);
        return new RatingSummary(ratings.size(), filmRatingService.getAverageForFilm(filmId));
    }

    @PostMapping
    public FilmRating rate(@PathVariable Long filmId, @Valid @RequestBody RatingRequest request) {
        filmService.get(filmId); // 404 si le film n'existe pas
        return filmRatingService.rate(filmId, request.getCustomerId(), request.getScore());
    }
}
