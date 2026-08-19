/**
 * FilmRatingPk interface — composite primary key for FilmRating.
 * Maps to com.aflami.dto.FilmRatingPk embeddable.
 */
export interface FilmRatingPk {
  filmId: number;
  customerId: number;
}

/**
 * FilmRating interface — represents a customer's rating of a film.
 * Maps to com.aflami.dto.FilmRating entity.
 * Uses embedded composite key (pk) containing filmId and customerId.
 */
export interface FilmRating {
  pk: FilmRatingPk;
  score: number;
}
