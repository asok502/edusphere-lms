import { Component, OnInit, inject, signal } from '@angular/core';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CourseService } from '../../../core/services/course.service';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { Course, Enrollment, Lesson } from '../../../core/models';

@Component({
  selector: 'app-lesson-viewer',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './lesson-viewer.component.html',
  styleUrl: './lesson-viewer.component.scss',
})
export class LessonViewerComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly courseService = inject(CourseService);
  private readonly enrollmentService = inject(EnrollmentService);
  private readonly sanitizer = inject(DomSanitizer);

  readonly course = signal<Course | null>(null);
  readonly currentLesson = signal<Lesson | null>(null);
  readonly safeVideoUrl = signal<SafeResourceUrl | null>(null);
  readonly orderedLessons = signal<Lesson[]>([]);
  readonly enrollment = signal<Enrollment | null>(null);
  readonly isLoading = signal(true);

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const courseId = Number(params.get('courseId'));
      const lessonId = Number(params.get('lessonId'));
      this.loadLesson(courseId, lessonId);
    });
  }

  goToLesson(lessonId: number): void {
    this.router.navigate(['/learning', this.course()!.id, 'lessons', lessonId]);
  }

  private updateSafeVideoUrl(lesson: Lesson | null): void {
    this.safeVideoUrl.set(lesson?.videoUrl ? this.sanitizer.bypassSecurityTrustResourceUrl(lesson.videoUrl) : null);
  }

  // TODO: this only advances progress when the student explicitly clicks the
  // button. Worth revisiting with a scroll/video-watched trigger so progress
  // tracks passively, but that needs product input on what "watched" means.
  markComplete(): void {
    const enrollment = this.enrollment();
    const lessons = this.orderedLessons();
    const current = this.currentLesson();
    if (!enrollment || !current) {
      return;
    }

    const currentIndex = lessons.findIndex((l) => l.id === current.id);
    const percent = Math.round(((currentIndex + 1) / lessons.length) * 100);
    const completed = percent >= 100;

    this.enrollmentService.updateProgress(enrollment.id, { progressPercent: percent, completed }).subscribe({
      next: (updated) => this.enrollment.set(updated),
    });
  }

  private loadLesson(courseId: number, lessonId: number): void {
    this.isLoading.set(true);
    forkJoin({
      course: this.courseService.getById(courseId),
      enrollments: this.enrollmentService.myEnrollments(),
    }).subscribe({
      next: ({ course, enrollments }) => {
        this.course.set(course);
        const sorted = [...course.lessons].sort((a, b) => a.orderIndex - b.orderIndex);
        this.orderedLessons.set(sorted);
        const resolvedLesson = sorted.find((l) => l.id === lessonId) ?? sorted[0] ?? null;
        this.currentLesson.set(resolvedLesson);
        this.updateSafeVideoUrl(resolvedLesson);
        this.enrollment.set(enrollments.find((e) => e.course.id === courseId) ?? null);
        this.isLoading.set(false);
      },
      error: () => this.isLoading.set(false),
    });
  }
}
