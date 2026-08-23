import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../api-config';
import { Seance } from '../models/seance.model';

@Injectable({ providedIn: 'root' })
export class SeanceService {
  private http = inject(HttpClient);
  private baseUrl = `${API_BASE_URL}/seances`;

  getAll(): Observable<Seance[]> {
    return this.http.get<Seance[]>(this.baseUrl);
  }
}
