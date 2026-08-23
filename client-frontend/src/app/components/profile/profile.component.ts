import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { User, AuthResponse } from '../../models/user.model';
import { environment } from '../../../environments/environment';

/**
 * ProfileComponent — displays and edits the current user's profile.
 * Calls GET /api/customers/{id} and PUT /api/customers/{id}.
 */
@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {

  user: User | null = null;
  firstname: string = '';
  lastname: string = '';
  email: string = '';
  isLoading: boolean = true;
  isSaving: boolean = false;

  private profileUrl = `${environment.apiUrl}/customers`;

  constructor(
    private authService: AuthService,
    private toastService: ToastService,
    private http: HttpClient,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.user = this.authService.getCurrentUser();
    if (!this.user) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadProfile();
  }

  /** Fetch latest profile from backend */
  loadProfile(): void {
    if (!this.user) return;
    this.isLoading = true;
    this.http.get<AuthResponse>(`${this.profileUrl}/${this.user.id}`).subscribe({
      next: (data: AuthResponse) => {
        this.firstname = data.firstname;
        this.lastname = data.lastname;
        this.email = data.email;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.toastService.error('Failed to load profile.');
      }
    });
  }

  /** Save profile changes */
  onSave(): void {
    if (!this.user) return;
    if (!this.firstname.trim() || !this.lastname.trim() || !this.email.trim()) {
      this.toastService.error('All fields are required.');
      return;
    }

    this.isSaving = true;
    const body = { firstname: this.firstname, lastname: this.lastname, email: this.email };
    this.http.put<AuthResponse>(`${this.profileUrl}/${this.user.id}`, body).subscribe({
      next: (data: AuthResponse) => {
        // Update localStorage and auth state
        const updatedUser: User = {
          id: data.id,
          firstname: data.firstname,
          lastname: data.lastname,
          email: data.email,
          role: data.role
        };
        localStorage.setItem('currentUser', JSON.stringify(updatedUser));
        this.user = updatedUser;
        // Trigger BehaviorSubject update via re-login pattern
        this.authService['currentUserSubject'].next(updatedUser);
        this.isSaving = false;
        this.toastService.success('Profile updated successfully!');
      },
      error: () => {
        this.isSaving = false;
        this.toastService.error('Failed to update profile.');
      }
    });
  }
}
