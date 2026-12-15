import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { Enrollment } from '../../../core/models';
import { ProgressBarComponent } from '../../../shared/components/progress-bar/progress-bar.component';

@Component({
  selector: 'app-my-learning',
  standalone: true,
  imports: [RouterLink, ProgressBarComponent],
  templateUrl: './my-learning.component.html',
  styleUrl: './my-learning.component.scss',
})
export class MyLearningComponent implements OnInit {
  private readonly enrollmentService = inject(EnrollmentService);

  readonly enrollments = signal<Enrollment[]>([]);
  readonly isLoading = signal(true);

  ngOnInit(): void {
    this.enrollmentService.myEnrollments().subscribe({
      next: (res) => {
        this.enrollments.set(res);
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false),
    });
  }

  firstLessonLink(enrollment: Enrollment): (string | number)[] {
    const firstLesson = [...enrollment.course.lessons].sort((a, b) => a.orderIndex - b.orderIndex)[0];
    if (!firstLesson) {
      return ['/courses', enrollment.course.id];
    }
    return ['/learning', enrollment.course.id, 'lessons', firstLesson.id];
  }
}
