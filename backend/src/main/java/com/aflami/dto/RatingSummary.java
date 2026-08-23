package com.aflami.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Resume des notes d'un film, expose par GET /api/films/{filmId}/ratings.
 */
@Getter
@AllArgsConstructor
public class RatingSummary {
    private final long count;
    private final double average;
}
