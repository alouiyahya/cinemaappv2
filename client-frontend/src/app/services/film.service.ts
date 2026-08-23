import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Film } from '../models/film.model';
import { Genre } from '../models/genre.model';
import { Nationalite } from '../models/nationalite.model';
import { Personne } from '../models/personne.model';
import { Media } from '../models/media.model';
import { environment } from '../../environments/environment';

/**
 * HalResponse — typed wrapper for Spring Data REST HAL+JSON responses.
 * Spring Data REST wraps collections in an _embedded object.
 */
interface HalResponse<T> {
  _embedded?: Record<string, T[]>;
}

/**
 * FilmService — Angular service for all film-related API communications.
 * Marked with @Injectable({ providedIn: 'root' }) to leverage Angular's
 * Singleton Dependency Injection mechanism.
 *
 * Injects HttpClient into the constructor using the shortcut pattern
 * constructor(private http: HttpClient) {} to avoid manual instantiation
 * and handle asynchronous requests.
 *
 * Service methods return RxJS Observable<T> streams that invoke
 * this.http.get<T>(url) or this.http.post<T>(url, body) targeting
 * backend endpoints (http://localhost:8080/api/...).
 */
@Injectable({
  providedIn: 'root'
})
export class FilmService {

  /** Base URL for the custom Film REST controller endpoints */
  private filmsUrl = `${environment.apiUrl}/films`;

  /** Base URLs for Spring Data REST auto-exposed repository endpoints */
  private genresUrl = `${environment.apiUrl}/genres`;
  private nationalitesUrl = `${environment.apiUrl}/nationalites`;
  private personnesUrl = `${environment.apiUrl}/personnes`;
  private mediasUrl = `${environment.apiUrl}/medias`;

  constructor(private http: HttpClient) {}

  // ===== Film CRUD Operations =====

  /** GET all films from the backend REST controller */
  getFilms(): Observable<Film[]> {
    return this.http.get<Film[]>(this.filmsUrl);
  }

  /** GET a single film by its ID */
  getFilmById(id: number): Observable<Film> {
    return this.http.get<Film>(`${this.filmsUrl}/${id}`);
  }

  /** POST — create a new film */
  createFilm(film: Film): Observable<Film> {
    return this.http.post<Film>(this.filmsUrl, film);
  }

  /** PUT — update an existing film */
  updateFilm(id: number, film: Film): Observable<Film> {
    return this.http.put<Film>(`${this.filmsUrl}/${id}`, film);
  }

  /** DELETE — remove a film by ID */
  deleteFilm(id: number): Observable<void> {
    return this.http.delete<void>(`${this.filmsUrl}/${id}`);
  }

  // ===== Genre (Spring Data REST) =====

  /** GET all genres via Spring Data REST auto-exposed endpoint */
  getGenres(): Observable<Genre[]> {
    return this.http.get<HalResponse<Genre>>(this.genresUrl).pipe(
      map((response: HalResponse<Genre>) => response._embedded?.['genres'] ?? [])
    );
  }

  // ===== Nationalite (Spring Data REST) =====

  /** GET all nationalities via Spring Data REST auto-exposed endpoint */
  getNationalites(): Observable<Nationalite[]> {
    return this.http.get<HalResponse<Nationalite>>(this.nationalitesUrl).pipe(
      map((response: HalResponse<Nationalite>) => response._embedded?.['nationalites'] ?? [])
    );
  }

  // ===== Personne (Spring Data REST) =====

  /** GET all personnes via Spring Data REST auto-exposed endpoint */
  getPersonnes(): Observable<Personne[]> {
    return this.http.get<HalResponse<Personne>>(this.personnesUrl).pipe(
      map((response: HalResponse<Personne>) => response._embedded?.['personnes'] ?? [])
    );
  }

  // ===== Media (Spring Data REST) =====

  /** GET all media resources via Spring Data REST auto-exposed endpoint */
  getMedias(): Observable<Media[]> {
    return this.http.get<HalResponse<Media>>(this.mediasUrl).pipe(
      map((response: HalResponse<Media>) => response._embedded?.['medias'] ?? [])
    );
  }

  /** GET media resources and filter client-side by film ID */
  getMediasByFilmId(filmId: number): Observable<Media[]> {
    return this.getMedias().pipe(
      map((medias: Media[]) =>
        medias.filter((m: Media) => m.film?.id === filmId)
      )
    );
  }
}
