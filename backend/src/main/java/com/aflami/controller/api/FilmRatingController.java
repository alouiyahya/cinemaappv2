package com.aflami.controller.api;

import com.aflami.model.FilmRating;
import com.aflami.repository.FilmRatingRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for film ratings.
 * The FilmRatingRepository is not exported by Spring Data REST (exported = false),
 * so this controller provides the necessary CRUD endpoints manually.
 *
 * Exposed under /api/filmRatings/** which is permitAll() in SecurityConfig.
 */
@RestController
@RequestMapping("/api/filmRatings")
@CrossOrigin(origins = "http://localhost:4200")
public class FilmRatingController {

    @Autowired
    private FilmRatingRepository filmRatingRepository;

    /**
     * GET /api/filmRatings/search/findByPkFilmId?filmId={filmId}
     * Returns all ratings for a specific film.
     * Path mirrors Spring Data REST search convention for frontend compatibility.
     */
    @GetMapping("/search/findByPkFilmId")
    public ResponseEntity<List<FilmRating>> findByPkFilmId(@RequestParam("filmId") Long filmId) {
        List<FilmRating> ratings = filmRatingRepository.findByPkFilmId(filmId);
        return ResponseEntity.ok(ratings);
    }

    /**
     * GET /api/filmRatings/search/findByPkFilmIdAndPkCustomerId?filmId={filmId}&customerId={customerId}
     * Returns a single rating for a specific film + customer combination.
     */
    @GetMapping("/search/findByPkFilmIdAndPkCustomerId")
    public ResponseEntity<FilmRating> findByFilmAndCustomer(
            @RequestParam("filmId") Long filmId,
            @RequestParam("customerId") Long customerId) {
        Optional<FilmRating> rating = filmRatingRepository.findByPkFilmIdAndPkCustomerId(filmId, customerId);
        return rating.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/filmRatings
     * Creates or updates a film rating (upsert via composite key).
     * Request body must include pk.filmId, pk.customerId, and score.
     */
    @PostMapping
    public ResponseEntity<FilmRating> submitRating(@RequestBody FilmRating rating) {
        if (rating.getPk() == null || rating.getPk().getFilmId() == null || rating.getPk().getCustomerId() == null) {
            return ResponseEntity.badRequest().build();
        }
        // If a rating already exists for this film+customer, update its score
        Optional<FilmRating> existing = filmRatingRepository.findByPkFilmIdAndPkCustomerId(
                rating.getPk().getFilmId(), rating.getPk().getCustomerId());
        if (existing.isPresent()) {
            existing.get().setScore(rating.getScore());
            FilmRating updated = filmRatingRepository.save(existing.get());
            return ResponseEntity.ok(updated);
        }
        FilmRating saved = filmRatingRepository.save(rating);
        return ResponseEntity.ok(saved);
    }

    /**
     * PUT /api/filmRatings
     * Updates an existing film rating.
     */
    @PutMapping
    public ResponseEntity<FilmRating> updateRating(@RequestBody FilmRating rating) {
        if (rating.getPk() == null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<FilmRating> existing = filmRatingRepository.findById(rating.getPk());
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        existing.get().setScore(rating.getScore());
        FilmRating updated = filmRatingRepository.save(existing.get());
        return ResponseEntity.ok(updated);
    }
}
