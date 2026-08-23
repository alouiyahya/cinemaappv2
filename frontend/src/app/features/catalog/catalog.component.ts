import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { FilmService } from '../../core/services/film.service';
import { GenreService } from '../../core/services/genre.service';
import { Film } from '../../core/models/film.model';
import { Genre } from '../../core/models/genre.model';

@Component({
  selector: 'app-catalog',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    MatCardModule,
    MatChipsModule,
    MatFormFieldModule,
    MatSelectModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './catalog.component.html',
  styleUrl: './catalog.component.scss',
})
export class CatalogComponent implements OnInit {
  private filmService = inject(FilmService);
  private genreService = inject(GenreService);

  loading = signal(true);
  films = signal<Film[]>([]);
  genres = signal<Genre[]>([]);
  selectedGenreId = signal<number | null>(null);

  filteredFilms = computed(() => {
    const genreId = this.selectedGenreId();
    const all = this.films();
    return genreId == null ? all : all.filter((f) => f.genre?.id === genreId);
  });

  ngOnInit(): void {
    this.genreService.getAll().subscribe((genres) => this.genres.set(genres));
    this.filmService.getAll().subscribe({
      next: (films) => {
        this.films.set(films);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  posterOf(film: Film): string | null {
    const image = film.medias?.find((m) => m.typeMedia === 'IMAGE');
    return image ? image.media : null;
  }
}
