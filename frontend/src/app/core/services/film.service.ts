import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api-config';
import { Film } from '../models/film.model';
import { Seance } from '../models/seance.model';

@Injectable({ providedIn: 'root' })
export class FilmService {
  private http = inject(HttpClient);
  private baseUrl = `${API_BASE_URL}/films`;

  getAll(): Observable<Film[]> {
    return this.http.get<Film[]>(this.baseUrl);
  }

  getById(id: number): Observable<Film> {
    return this.http.get<Film>(`${this.baseUrl}/${id}`);
  }

  getSeances(filmId: number): Observable<Seance[]> {
    return this.http.get<Seance[]>(`${this.baseUrl}/${filmId}/seances`);
  }
}
