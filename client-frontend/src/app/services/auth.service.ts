import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { map } from 'rxjs/operators';
import { User, LoginRequest, RegisterRequest, AuthResponse } from '../models/user.model';
import { environment } from '../../environments/environment';

/**
 * AuthService — manages authentication state and communicates with
 * the backend /api/auth/** endpoints.
 *
 * Uses @Injectable({ providedIn: 'root' }) for singleton DI.
 * Stores authenticated user in localStorage and exposes a reactive
 * currentUser$ Observable stream for components to subscribe to.
 */
@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private loginUrl = `${environment.apiUrl}/auth/login`;
  private registerUrl = `${environment.apiUrl}/auth/register`;
  private meUrl = `${environment.apiUrl}/auth/me`;

  private currentUserSubject = new BehaviorSubject<User | null>(null);

  /** Observable stream of the current authenticated user */
  currentUser$: Observable<User | null> = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    this.restoreSession();
  }

  /**
   * POST /api/auth/login — validates email + password against the backend.
   * On success, stores the user in localStorage and updates the BehaviorSubject.
   */
  login(request: LoginRequest): Observable<User> {
    return this.http.post<AuthResponse>(this.loginUrl, request).pipe(
      map((response: AuthResponse) => {
        const user: User = {
          id: response.id,
          firstname: response.firstname,
          lastname: response.lastname,
          email: response.email,
          role: response.role
        };
        localStorage.setItem('currentUser', JSON.stringify(user));
        this.currentUserSubject.next(user);
        return user;
      })
    );
  }

  /**
   * POST /api/auth/register — creates a new customer account.
   * On success, stores the user in localStorage (auto-login after register).
   */
  register(request: RegisterRequest): Observable<User> {
    return this.http.post<AuthResponse>(this.registerUrl, request).pipe(
      map((response: AuthResponse) => {
        const user: User = {
          id: response.id,
          firstname: response.firstname,
          lastname: response.lastname,
          email: response.email,
          role: response.role
        };
        localStorage.setItem('currentUser', JSON.stringify(user));
        this.currentUserSubject.next(user);
        return user;
      })
    );
  }

  /** Log out the current user and clear stored credentials */
  logout(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
  }

  /** Check if a user is currently authenticated */
  isLoggedIn(): boolean {
    return !!localStorage.getItem('currentUser');
  }

  /** Check if the current user has ADMIN role */
  isAdmin(): boolean {
    const user = this.currentUserSubject.value;
    return user !== null && user.role === 'ADMIN';
  }

  /** Get the current user synchronously */
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  /** Get the stored token (for interceptor — currently unused since /api/** is permitAll) */
  getToken(): string | null {
    return localStorage.getItem('authToken');
  }

  /** Restore the session from localStorage on app startup */
  private restoreSession(): void {
    const storedUser: string | null = localStorage.getItem('currentUser');
    if (storedUser) {
      try {
        const user: User = JSON.parse(storedUser) as User;
        this.currentUserSubject.next(user);
      } catch {
        localStorage.removeItem('currentUser');
      }
    }
  }
}
