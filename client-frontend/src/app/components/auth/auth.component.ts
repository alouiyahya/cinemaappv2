import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { LoginRequest, RegisterRequest } from '../../models/user.model';

/**
 * AuthComponent — dual-view component with login and register tabs.
 * Uses two-way data binding [(ngModel)] on form fields.
 * Delegates to AuthService for authentication logic.
 */
@Component({
  selector: 'app-auth',
  templateUrl: './auth.component.html',
  styleUrls: ['./auth.component.css']
})
export class AuthComponent {

  /** Current active tab: 'login' or 'register' */
  activeTab: 'login' | 'register' = 'login';

  /** Login form fields */
  loginForm: LoginRequest = { email: '', password: '' };

  /** Register form fields */
  registerForm: RegisterRequest = { firstname: '', lastname: '', email: '', password: '' };

  /** Confirm password for register */
  confirmPassword: string = '';

  /** UI state */
  isLoading: boolean = false;
  errorMessage: string = '';

  constructor(
    private authService: AuthService,
    private toastService: ToastService,
    private router: Router
  ) {
    // Redirect to films if already authenticated
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/films']);
    }
  }

  /** Switch between login and register tabs */
  switchTab(tab: 'login' | 'register'): void {
    this.activeTab = tab;
    this.errorMessage = '';
  }

  /** Handle login form submission */
  onLogin(): void {
    if (!this.loginForm.email || !this.loginForm.password) {
      this.errorMessage = 'Please enter both email and password.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.authService.login(this.loginForm).subscribe({
      next: () => {
        this.isLoading = false;
        this.toastService.success('Welcome back!');
        this.router.navigate(['/films']);
      },
      error: (err: any) => {
        this.isLoading = false;
        if (err.status === 401) {
          this.errorMessage = 'Invalid email or password.';
        } else {
          this.errorMessage = 'Login failed. Please try again later.';
        }
      }
    });
  }

  /** Handle register form submission */
  onRegister(): void {
    if (!this.registerForm.firstname || !this.registerForm.lastname ||
        !this.registerForm.email || !this.registerForm.password) {
      this.errorMessage = 'All fields are required.';
      return;
    }

    if (this.registerForm.password !== this.confirmPassword) {
      this.errorMessage = 'Passwords do not match.';
      return;
    }

    if (this.registerForm.password.length < 4) {
      this.errorMessage = 'Password must be at least 4 characters.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.authService.register(this.registerForm).subscribe({
      next: () => {
        this.isLoading = false;
        this.toastService.success('Account created successfully!');
        this.router.navigate(['/films']);
      },
      error: (err: any) => {
        this.isLoading = false;
        if (err.status === 400) {
          this.errorMessage = 'An account with this email already exists.';
        } else {
          this.errorMessage = 'Registration failed. Please try again later.';
        }
      }
    });
  }
}
