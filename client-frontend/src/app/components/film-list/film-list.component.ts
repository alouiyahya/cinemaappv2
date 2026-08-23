import { Component, OnInit } from '@angular/core';
import { FilmService } from '../../services/film.service';
import { Film } from '../../models/film.model';
import { Router } from '@angular/router';

/**
 * FilmListComponent — parent component that fetches and displays the
 * complete list of movies from the backend.
 *
 * Uses the ngOnInit() lifecycle hook (NOT the constructor) to invoke
 * the asynchronous HTTP service — this avoids blocking UI rendering.
 *
 * Injects FilmService into the constructor via Angular's Dependency Injection.
 */
@Component({
  selector: 'app-film-list',
  templateUrl: './film-list.component.html',
  styleUrls: ['./film-list.component.css']
})
export class FilmListComponent implements OnInit {

  /** Array of films fetched from the backend */
  films: Film[] = [];

  /** Loading state indicator */
  isLoading: boolean = true;

  /** Error message if the API call fails */
  errorMessage: string = '';

  /** Search filter term */
  searchQuery: string = '';

  /** Pagination */
  pageSize: number = 6;
  currentPage: number = 1;

  constructor(
    private filmService: FilmService,
    private router: Router
  ) {}

  /**
   * ngOnInit() — Angular lifecycle hook called once the component is initialized.
   * We invoke the asynchronous HTTP service HERE rather than in the constructor
   * to avoid blocking UI rendering.
   *
   * Calls this.filmService.getFilms().subscribe({ next: (films) => this.films = films })
   * to safely assign the emitted array from the Observable<Film[]> stream.
   */
  ngOnInit(): void {
    this.loadFilms();
  }

  /** Fetch all films from the backend API */
  loadFilms(): void {
    this.isLoading = true;
    this.filmService.getFilms().subscribe({
      next: (films: Film[]) => {
        this.films = films;
        this.isLoading = false;
      },
      error: (err: unknown) => {
        this.errorMessage = 'Failed to load movies. Please try again later.';
        this.isLoading = false;
        console.error('Error loading films:', err);
      }
    });
  }

  /** Handle movie selection from child FilmItemComponent via @Output() event */
  onMovieSelected(filmId: number): void {
    this.router.navigate(['/films', filmId]);
  }

  /** Filtered films based on search query */
  get filteredFilms(): Film[] {
    if (!this.searchQuery.trim()) {
      return this.films;
    }
    const query: string = this.searchQuery.toLowerCase();
    return this.films.filter((film: Film) =>
      film.titre.toLowerCase().includes(query) ||
      film.genre?.libelle?.toLowerCase().includes(query) ||
      film.realisateur?.nom?.toLowerCase().includes(query)
    );
  }

  /** Total number of pages */
  get totalPages(): number {
    return Math.ceil(this.filteredFilms.length / this.pageSize) || 1;
  }

  /** Films for the current page */
  get paginatedFilms(): Film[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filteredFilms.slice(start, start + this.pageSize);
  }

  /** Navigate to a specific page */
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }

  /** Get array of page numbers for display */
  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }
}
