import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CourseService } from '../../../core/services/course.service';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { ReviewService } from '../../../core/services/review.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { Course, Enrollment, Review } from '../../../core/models';
import { StarRatingComponent } from '../../../shared/components/star-rating/star-rating.component';
import { ProgressBarComponent } from '../../../shared/components/progress-bar/progress-bar.component';

@Component({
  selector: 'app-course-detail',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, StarRatingComponent, ProgressBarComponent],
  templateUrl: './course-detail.component.html',
  styleUrl: './course-detail.component.scss',
})
export class CourseDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly courseService = inject(CourseService);
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly reviewService = inject(ReviewService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  protected readonly auth = inject(AuthService);

  private courseId = 0;

  readonly course = signal<Course | null>(null);
  readonly reviews = signal<Review[]>([]);
  readonly myEnrollment = signal<Enrollment | null>(null);
  readonly isLoading = signal(true);
  readonly isEnrolling = signal(false);
  readonly isSubmittingReview = signal(false);

  readonly reviewForm = this.fb.nonNullable.group({
    rating: [5, [Validators.required, Validators.min(1), Validators.max(5)]],
    comment: ['', [Validators.required, Validators.minLength(5)]],
  });

  protected readonly ratingOptions = [5, 4, 3, 2, 1];

  ngOnInit(): void {
    this.courseId = Number(this.route.snapshot.paramMap.get('id'));

    forkJoin({
      course: this.courseService.getById(this.courseId),
      reviews: this.reviewService.listForCourse(this.courseId),
    }).subscribe({
      next: ({ course, reviews }) => {
        this.course.set(course);
        this.reviews.set(reviews);
        this.isLoading.set(false);
        if (this.auth.hasRole('STUDENT')) {
          this.loadEnrollmentStatus();
        }
      },
      error: () => this.isLoading.set(false),
    });
  }

  enroll(): void {
    this.isEnrolling.set(true);
    this.courseService.enroll(this.courseId).subscribe({
      next: () => {
        this.toast.success('You are enrolled! Head to My Learning to get started.');
        this.isEnrolling.set(false);
        this.loadEnrollmentStatus();
      },
      error: (err) => {
        this.isEnrolling.set(false);
        if (err.status === 409) {
          this.toast.info('You are already enrolled in this course.');
        } else {
          this.toast.error(err.error?.message ?? 'Could not enroll right now.');
        }
      },
    });
  }

  submitReview(): void {
    if (this.reviewForm.invalid) {
      this.reviewForm.markAllAsTouched();
      return;
    }

    this.isSubmittingReview.set(true);
    this.reviewService.submit(this.courseId, this.reviewForm.getRawValue()).subscribe({
      next: (review) => {
        this.reviews.update((list) => [review, ...list]);
        this.reviewForm.reset({ rating: 5, comment: '' });
        this.isSubmittingReview.set(false);
        this.toast.success('Thanks for your review.');
      },
      error: (err) => {
        this.isSubmittingReview.set(false);
        this.toast.error(err.error?.message ?? 'Could not submit review.');
      },
    });
  }

  private loadEnrollmentStatus(): void {
    this.enrollmentService.myEnrollments().subscribe({
      next: (enrollments) => {
        const match = enrollments.find((e) => e.course.id === this.courseId);
        this.myEnrollment.set(match ?? null);
      },
    });
  }
}
