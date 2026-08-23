import { Component } from '@angular/core';
import { AuthService } from './services/auth.service';
import { User } from './models/user.model';
import { Router } from '@angular/router';

/**
 * AppComponent — the root component (selector: app-root).
 *
 * Its template in app.component.html contains the top-level layout
 * with a <nav> bar utilizing routerLink attributes instead of standard
 * href tags to preserve Single Page Application state, alongside a
 * <router-outlet></router-outlet> tag to render route views dynamically.
 */
@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {

  title: string = 'CineProject';

  /** Current authenticated user (null if not logged in) */
  currentUser: User | null = null;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {
    // Subscribe to authentication state changes
    this.authService.currentUser$.subscribe((user: User | null) => {
      this.currentUser = user;
    });
  }

  /** Handle logout */
  onLogout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  /** Check if user is authenticated */
  get isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  /** Check if current user has ADMIN role */
  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }
}
