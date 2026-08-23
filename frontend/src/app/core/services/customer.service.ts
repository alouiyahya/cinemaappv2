import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { API_BASE_URL } from '../api-config';
import { Customer } from '../models/customer.model';

const STORAGE_KEY = 'aflami-customer';

/**
 * Pas de vrai login client dans ce projet (voir limitations) : on identifie
 * simplement le client par un enregistrement (nom/prenom/email), garde en
 * localStorage pour pouvoir noter des films sans le ressaisir a chaque fois.
 */
@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  private baseUrl = `${API_BASE_URL}/customers`;

  register(customer: Omit<Customer, 'id'>): Observable<Customer> {
    return this.http
      .post<Customer>(this.baseUrl, customer)
      .pipe(tap((saved) => this.setCurrentCustomer(saved)));
  }

  getCurrentCustomer(): Customer | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as Customer) : null;
  }

  setCurrentCustomer(customer: Customer): void {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(customer));
  }

  clearCurrentCustomer(): void {
    localStorage.removeItem(STORAGE_KEY);
  }
}
