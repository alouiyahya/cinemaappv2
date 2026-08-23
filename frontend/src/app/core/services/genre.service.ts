import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api-config';
import { Genre } from '../models/genre.model';

@Injectable({ providedIn: 'root' })
export class GenreService {
  private http = inject(HttpClient);
  private baseUrl = `${API_BASE_URL}/genres`;

  getAll(): Observable<Genre[]> {
    return this.http.get<Genre[]>(this.baseUrl);
  }
}
