import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FilmService } from '../../services/film.service';
import { SeanceService } from '../../services/seance.service';
import { RatingService } from '../../services/rating.service';
import { Film } from '../../models/film.model';
import { Seance } from '../../models/seance.model';
import { Media } from '../../models/media.model';
import { FilmRating } from '../../models/film-rating.model';

/**
 * FilmDetailComponent — displays detailed information about a single film,
 * including its showtimes (Seance), media trailers (Media), and ratings (FilmRating).
 *
 * Injects ActivatedRoute into the constructor using dependency injection and
 * extracts route parameters inside ngOnInit() via this.route.snapshot.params['id']
 * to fetch the specific movie from backend APIs.
 */
@Component({
  selector: 'app-film-detail',
  templateUrl: './film-detail.component.html',
  styleUrls: ['./film-detail.component.css']
})
export class FilmDetailComponent implements OnInit {

  /** The film being displayed */
  film: Film | null = null;

  /** Showtimes associated with this film */
  seances: Seance[] = [];

  /** Media resources (images/videos) for this film */
  medias: Media[] = [];

  /** Ratings for this film */
  ratings: FilmRating[] = [];

  /** Average rating score */
  averageScore: number = 0;

  /** Loading and error states */
  isLoading: boolean = true;
  errorMessage: string = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private filmService: FilmService,
    private seanceService: SeanceService,
    private ratingService: RatingService
  ) {}

  /**
   * ngOnInit() — extracts the route parameter 'id' using
   * this.route.snapshot.params['id'] and fetches the film details,
   * showtimes, media, and ratings from backend APIs.
   */
  ngOnInit(): void {
    const filmId: number = +this.route.snapshot.params['id'];
    if (filmId) {
      this.loadFilmDetails(filmId);
    }
  }

  /** Load all details for a specific film */
  loadFilmDetails(id: number): void {
    this.isLoading = true;

    // Fetch film details
    this.filmService.getFilmById(id).subscribe({
      next: (film: Film) => {
        this.film = film;
        this.isLoading = false;
      },
      error: (err: unknown) => {
        this.errorMessage = 'Failed to load movie details.';
        this.isLoading = false;
        console.error('Error loading film:', err);
      }
    });

    // Fetch showtimes for this film
    this.seanceService.getSeancesByFilmId(id).subscribe({
      next: (seances: Seance[]) => {
        this.seances = seances;
      },
      error: () => {
        this.seances = [];
      }
    });

    // Fetch media for this film
    this.filmService.getMediasByFilmId(id).subscribe({
      next: (medias: Media[]) => {
        this.medias = medias;
      },
      error: () => {
        this.medias = [];
      }
    });

    // Fetch ratings for this film
    this.ratingService.getRatingsByFilmId(id).subscribe({
      next: (ratings: FilmRating[]) => {
        this.ratings = ratings;
        this.averageScore = this.ratingService.calculateAverageScore(ratings);
      },
      error: () => {
        this.ratings = [];
        this.averageScore = 0;
      }
    });
  }

  /** Navigate back to the film list */
  goBack(): void {
    this.router.navigate(['/films']);
  }

  /** Format duration */
  get formattedDuration(): string {
    if (!this.film) { return ''; }
    const hours: number = Math.floor(this.film.duree / 60);
    const minutes: number = this.film.duree % 60;
    if (hours === 0) { return `${minutes}m`; }
    return `${hours}h ${minutes}m`;
  }

  /** Default fallback poster image */
  private static readonly DEFAULT_POSTER = 'https://placehold.co/400x600/1a1a1a/cccccc?text=Poster';

  /** Get star rating display (1-5 scale) */
  get starRating(): number[] {
    const stars: number = Math.round(this.averageScore / 2);
    return Array(5).fill(0).map((_: number, i: number) => i < stars ? 1 : 0);
  }

  /** Fallback to default poster if the image fails to load */
  onImageError(event: Event): void {
    const img = event.target as HTMLImageElement;
    if (img.src !== FilmDetailComponent.DEFAULT_POSTER) {
      img.src = FilmDetailComponent.DEFAULT_POSTER;
    }
  }
}
