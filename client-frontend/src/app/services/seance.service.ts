import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Seance } from '../models/seance.model';
import { environment } from '../../environments/environment';

/**
 * HalResponse — typed wrapper for Spring Data REST HAL+JSON responses.
 */
interface HalResponse<T> {
  _embedded?: Record<string, T[]>;
}

/**
 * SeanceService — Angular service for all screening/showtime API communications.
 * Marked with @Injectable({ providedIn: 'root' }) to leverage Angular's
 * Singleton Dependency Injection mechanism.
 *
 * Injects HttpClient into the constructor using the shortcut pattern
 * constructor(private http: HttpClient) {} to avoid manual instantiation.
 *
 * The backend exposes seances via Spring Data REST at /api/seances.
 */
@Injectable({
  providedIn: 'root'
})
export class SeanceService {

  private seancesUrl = `${environment.apiUrl}/seances`;

  constructor(private http: HttpClient) {}

  /** GET all seances from the Spring Data REST endpoint */
  getSeances(): Observable<Seance[]> {
    return this.http.get<HalResponse<Seance>>(this.seancesUrl).pipe(
      map((response: HalResponse<Seance>) => response._embedded?.['seances'] ?? [])
    );
  }

  /** GET a single seance by ID */
  getSeanceById(id: number): Observable<Seance> {
    return this.http.get<Seance>(`${this.seancesUrl}/${id}`);
  }

  /** GET seances filtered by a specific film ID (client-side filter) */
  getSeancesByFilmId(filmId: number): Observable<Seance[]> {
    return this.getSeances().pipe(
      map((seances: Seance[]) =>
        seances.filter((s: Seance) => s.film?.id === filmId)
      )
    );
  }

  /** POST — create a new seance */
  createSeance(seance: Seance): Observable<Seance> {
    return this.http.post<Seance>(this.seancesUrl, seance);
  }

  /** DELETE — remove a seance by ID */
  deleteSeance(id: number): Observable<void> {
    return this.http.delete<void>(`${this.seancesUrl}/${id}`);
  }
}
