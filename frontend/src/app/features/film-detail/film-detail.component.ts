import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';

import { FilmService } from '../../core/services/film.service';
import { RatingService } from '../../core/services/rating.service';
import { CustomerService } from '../../core/services/customer.service';
import { Film } from '../../core/models/film.model';
import { Seance } from '../../core/models/seance.model';
import { RatingSummary } from '../../core/models/customer.model';

@Component({
  selector: 'app-film-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    MatCardModule,
    MatChipsModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './film-detail.component.html',
  styleUrl: './film-detail.component.scss',
})
export class FilmDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private filmService = inject(FilmService);
  private ratingService = inject(RatingService);
  private customerService = inject(CustomerService);
  private snackBar = inject(MatSnackBar);

  loading = signal(true);
  film = signal<Film | null>(null);
  seances = signal<Seance[]>([]);
  ratingSummary = signal<RatingSummary | null>(null);
  stars = [1, 2, 3, 4, 5];

  get isRegistered(): boolean {
    return this.customerService.getCurrentCustomer() !== null;
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.filmService.getById(id).subscribe({
      next: (film) => {
        this.film.set(film);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
    this.filmService.getSeances(id).subscribe((seances) => this.seances.set(seances));
    this.ratingService.getSummary(id).subscribe((summary) => this.ratingSummary.set(summary));
  }

  posterOf(film: Film): string | null {
    const image = film.medias?.find((m) => m.typeMedia === 'IMAGE');
    return image ? image.media : null;
  }

  castNames(film: Film): string {
    return (film.acteurs ?? []).map((a) => `${a.prenom} ${a.nom}`).join(', ');
  }

  rate(score: number): void {
    const film = this.film();
    const customer = this.customerService.getCurrentCustomer();
    if (!film || !customer) {
      return;
    }
    this.ratingService.rate(film.id, customer.id, score).subscribe(() => {
      this.snackBar.open('Merci pour votre note !', 'Fermer', { duration: 3000 });
      this.ratingService.getSummary(film.id).subscribe((summary) => this.ratingSummary.set(summary));
    });
  }
}
