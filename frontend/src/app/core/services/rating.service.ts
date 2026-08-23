import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api-config';
import { RatingSummary } from '../models/customer.model';

@Injectable({ providedIn: 'root' })
export class RatingService {
  private http = inject(HttpClient);

  getSummary(filmId: number): Observable<RatingSummary> {
    return this.http.get<RatingSummary>(`${API_BASE_URL}/films/${filmId}/ratings`);
  }

  rate(filmId: number, customerId: number, score: number): Observable<unknown> {
    return this.http.post(`${API_BASE_URL}/films/${filmId}/ratings`, { customerId, score });
  }
}
