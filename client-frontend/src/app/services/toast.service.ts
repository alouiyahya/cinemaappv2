import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

export interface Toast {
  message: string;
  type: 'success' | 'error' | 'info';
}

/**
 * ToastService — manages toast notification messages via BehaviorSubject.
 * Components inject this to show success/error/info feedback.
 */
@Injectable({
  providedIn: 'root'
})
export class ToastService {

  private toastSubject = new BehaviorSubject<Toast | null>(null);
  toast$: Observable<Toast | null> = this.toastSubject.asObservable();

  private timeoutId: ReturnType<typeof setTimeout> | null = null;

  /** Show a success toast (auto-dismiss after 3s) */
  success(message: string): void {
    this.show({ message, type: 'success' });
  }

  /** Show an error toast (auto-dismiss after 5s) */
  error(message: string): void {
    this.show({ message, type: 'error' }, 5000);
  }

  /** Show an info toast (auto-dismiss after 3s) */
  info(message: string): void {
    this.show({ message, type: 'info' });
  }

  /** Dismiss the current toast */
  dismiss(): void {
    if (this.timeoutId) {
      clearTimeout(this.timeoutId);
      this.timeoutId = null;
    }
    this.toastSubject.next(null);
  }

  private show(toast: Toast, duration: number = 3000): void {
    if (this.timeoutId) {
      clearTimeout(this.timeoutId);
    }
    this.toastSubject.next(toast);
    this.timeoutId = setTimeout(() => this.dismiss(), duration);
  }
}
