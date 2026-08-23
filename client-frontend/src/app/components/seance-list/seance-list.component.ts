import { Component, Input } from '@angular/core';
import { Seance } from '../../models/seance.model';

/**
 * SeanceListComponent — displays a list of movie screening showtimes.
 * Receives the seances array via @Input() property binding from the parent.
 */
@Component({
  selector: 'app-seance-list',
  templateUrl: './seance-list.component.html',
  styleUrls: ['./seance-list.component.css']
})
export class SeanceListComponent {

  /** @Input() — receives showtimes from parent component */
  @Input() seances: Seance[] = [];

  /** Format a date string for display */
  formatDate(dateStr: string): string {
    if (!dateStr) { return ''; }
    try {
      const date: Date = new Date(dateStr);
      return date.toLocaleDateString('en-US', {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      });
    } catch {
      return dateStr;
    }
  }

  /** Format a time string for display */
  formatTime(timeStr: string): string {
    if (!timeStr) { return ''; }
    // Backend returns time as HH:mm or a full datetime
    if (timeStr.includes(':')) {
      const parts: string[] = timeStr.split(':');
      return `${parts[0]}:${parts[1]}`;
    }
    return timeStr;
  }
}
