import { Component, Input, Output, EventEmitter } from '@angular/core';
import { Film } from '../../models/film.model';

/**
 * FilmItemComponent — child component that renders a single movie card.
 *
 * Declares an @Input() film: Film property to receive parent data via
 * property binding [film]="movie".
 *
 * Declares an @Output() selectMovie = new EventEmitter<number>() event
 * emitter to notify the parent component whenever a user clicks the card,
 * triggering this.selectMovie.emit(this.film.id).
 */
@Component({
  selector: 'app-film-item',
  templateUrl: './film-item.component.html',
  styleUrls: ['./film-item.component.css']
})
export class FilmItemComponent {

  /** @Input() — receives the Film object from the parent via property binding */
  @Input() film!: Film;

  /** @Output() — emits the film ID to the parent when the card is clicked */
  @Output() selectMovie = new EventEmitter<number>();

  /** Notify the parent component that this film was selected */
  onCardClick(): void {
    this.selectMovie.emit(this.film.id);
  }

  /** Format duration in minutes to "Xh Ym" format */
  get formattedDuration(): string {
    const hours: number = Math.floor(this.film.duree / 60);
    const minutes: number = this.film.duree % 60;
    if (hours === 0) {
      return `${minutes}m`;
    }
    return `${hours}h ${minutes}m`;
  }

  /** Default fallback poster image */
  private static readonly DEFAULT_POSTER = 'https://placehold.co/300x450/1a1a1a/cccccc?text=Poster';

  /** Get the poster image URL (use placehold.co with film title) */
  get posterUrl(): string {
    return `https://placehold.co/300x450/1a1a1a/808080?text=${encodeURIComponent(this.film.titre)}`;
  }

  /** Fallback to default poster if the image fails to load */
  onImageError(event: Event): void {
    const img = event.target as HTMLImageElement;
    if (img.src !== FilmItemComponent.DEFAULT_POSTER) {
      img.src = FilmItemComponent.DEFAULT_POSTER;
    }
  }
}
