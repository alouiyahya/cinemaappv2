import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FilmRating } from '../models/film-rating.model';
import { environment } from '../../environments/environment';

/**
 * RatingService — Angular service for film rating API communications.
 * Marked with @Injectable({ providedIn: 'root' }) for singleton DI.
 *
 * Communicates with the custom FilmRatingController at /api/filmRatings/**.
 * The FilmRatingRepository is NOT auto-exposed by Spring Data REST,
 * so all endpoints are served by the custom @RestController.
 */
@Injectable({
  providedIn: 'root'
})
export class RatingService {

  private ratingsUrl = `${environment.apiUrl}/filmRatings`;

  constructor(private http: HttpClient) {}

  /** GET all ratings for a specific film */
  getRatingsByFilmId(filmId: number): Observable<FilmRating[]> {
    return this.http.get<FilmRating[]>(
      `${this.ratingsUrl}/search/findByPkFilmId`,
      { params: { filmId: filmId.toString() } }
    );
  }

  /** GET a single rating for a specific film + customer combination */
  getRatingByFilmAndCustomer(filmId: number, customerId: number): Observable<FilmRating> {
    return this.http.get<FilmRating>(
      `${this.ratingsUrl}/search/findByPkFilmIdAndPkCustomerId`,
      { params: { filmId: filmId.toString(), customerId: customerId.toString() } }
    );
  }

  /** POST — submit a new film rating (upsert: creates or updates if exists) */
  submitRating(rating: FilmRating): Observable<FilmRating> {
    return this.http.post<FilmRating>(this.ratingsUrl, rating);
  }

  /** PUT — update an existing rating */
  updateRating(rating: FilmRating): Observable<FilmRating> {
    return this.http.put<FilmRating>(this.ratingsUrl, rating);
  }

  /**
   * Calculate the average score for a list of ratings.
   * Returns 0 if the array is empty.
   */
  calculateAverageScore(ratings: FilmRating[]): number {
    if (ratings.length === 0) {
      return 0;
    }
    const totalScore: number = ratings.reduce(
      (sum: number, r: FilmRating) => sum + (r.score ?? 0), 0
    );
    return Math.round((totalScore / ratings.length) * 10) / 10;
  }
}
