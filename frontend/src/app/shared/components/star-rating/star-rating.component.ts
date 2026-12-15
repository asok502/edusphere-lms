import { Component, input } from '@angular/core';

/**
 * Read-only star display for an average rating (0-5, supports halves visually
 * by rounding -- the backend only ever sends decimal averages, never half-star
 * selections from the user, so no interactive mode is needed here).
 */
@Component({
  selector: 'app-star-rating',
  standalone: true,
  template: `
    <span class="star-rating" [attr.aria-label]="rating() + ' out of 5 stars'">
      @for (star of stars; track star) {
        <span class="star" [class.filled]="star <= roundedRating">★</span>
      }
      @if (showValue()) {
        <span class="rating-value">{{ rating().toFixed(1) }}</span>
      }
    </span>
  `,
  styleUrl: './star-rating.component.scss',
})
export class StarRatingComponent {
  readonly rating = input<number>(0);
  readonly showValue = input<boolean>(true);
  protected readonly stars = [1, 2, 3, 4, 5];

  protected get roundedRating(): number {
    return Math.round(this.rating());
  }
}
