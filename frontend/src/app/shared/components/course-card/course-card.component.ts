import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Course } from '../../../core/models';
import { StarRatingComponent } from '../star-rating/star-rating.component';

// A small rotating palette so adjacent cards without a real thumbnail don't
// all look identical -- picked by hashing the course id, not randomly, so a
// given course always renders the same gradient across reloads.
const GRADIENTS = [
  'linear-gradient(135deg, #8b5cf6, #ec4899)',
  'linear-gradient(135deg, #f97316, #f43f5e)',
  'linear-gradient(135deg, #06b6d4, #6366f1)',
  'linear-gradient(135deg, #10b981, #3b82f6)',
  'linear-gradient(135deg, #f59e0b, #ec4899)',
];

@Component({
  selector: 'app-course-card',
  standalone: true,
  imports: [RouterLink, StarRatingComponent],
  templateUrl: './course-card.component.html',
  styleUrl: './course-card.component.scss',
})
export class CourseCardComponent {
  readonly course = input.required<Course>();

  protected readonly initials = computed(() => {
    const words = this.course().title.trim().split(/\s+/).slice(0, 2);
    return words.map((w) => w.charAt(0).toUpperCase()).join('');
  });

  protected readonly gradient = computed(() => GRADIENTS[this.course().id % GRADIENTS.length]);
}
