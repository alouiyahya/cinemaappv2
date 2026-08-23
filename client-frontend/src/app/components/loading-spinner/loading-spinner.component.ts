import { Component, Input } from '@angular/core';

/**
 * LoadingSpinnerComponent — reusable loading spinner.
 * Usage: <app-loading-spinner [message]="'Loading...'"></app-loading-spinner>
 */
@Component({
  selector: 'app-loading-spinner',
  template: `
    <div class="spinner-container">
      <div class="spinner"></div>
      <p *ngIf="message">{{ message }}</p>
    </div>
  `,
  styles: [`
    .spinner-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 3rem;
      color: var(--text-secondary, #aaa);
    }
    .spinner {
      width: 48px;
      height: 48px;
      border: 4px solid var(--bg-surface, #333);
      border-top: 4px solid var(--primary, #e50914);
      border-radius: 50%;
      animation: spin 0.8s linear infinite;
      margin-bottom: 1rem;
    }
    @keyframes spin {
      0% { transform: rotate(0deg); }
      100% { transform: rotate(360deg); }
    }
  `]
})
export class LoadingSpinnerComponent {
  @Input() message: string = 'Loading...';
}
