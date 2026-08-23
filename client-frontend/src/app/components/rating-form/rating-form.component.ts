import { Component, Input, OnInit } from '@angular/core';
import { RatingService } from '../../services/rating.service';
import { FilmRating, FilmRatingPk } from '../../models/film-rating.model';

/**
 * RatingFormComponent — form for submitting a film rating.
 *
 * Implements two-way data binding using [(ngModel)] on input fields
 * so they synchronously update TypeScript model fields and vice versa.
 *
 * The submit action is bound via event binding (click)="submitRating()".
 */
@Component({
  selector: 'app-rating-form',
  templateUrl: './rating-form.component.html',
  styleUrls: ['./rating-form.component.css']
})
export class RatingFormComponent implements OnInit {

  /** @Input() — the film ID to rate */
  @Input() filmId!: number;

  /** The new rating object bound to the form via two-way data binding [(ngModel)] */
  newRating: { score: number; commentaire: string; customerId: number } = {
    score: 5,
    commentaire: '',
    customerId: 1
  };

  /** Submission state */
  isSubmitted: boolean = false;
  submitMessage: string = '';
  isSubmitting: boolean = false;

  /** Available score options (1-10) */
  scoreOptions: number[] = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10];

  constructor(private ratingService: RatingService) {}

  ngOnInit(): void {
    // Component initialized
  }

  /**
   * Submit the rating to the backend.
   * Triggered via event binding: (click)="submitRating()"
   */
  submitRating(): void {
    if (!this.filmId || this.isSubmitting) { return; }

    this.isSubmitting = true;
    this.isSubmitted = false;

    const rating: FilmRating = {
      pk: {
        filmId: this.filmId,
        customerId: this.newRating.customerId
      } as FilmRatingPk,
      score: this.newRating.score
    };

    this.ratingService.submitRating(rating).subscribe({
      next: () => {
        this.submitMessage = 'Rating submitted successfully!';
        this.isSubmitted = true;
        this.isSubmitting = false;
        // Reset form
        this.newRating.score = 5;
        this.newRating.commentaire = '';
      },
      error: (err: unknown) => {
        this.submitMessage = 'Failed to submit rating. Please try again.';
        this.isSubmitted = true;
        this.isSubmitting = false;
        console.error('Error submitting rating:', err);
      }
    });
  }
}
