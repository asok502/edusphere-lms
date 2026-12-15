import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ChartConfiguration } from 'chart.js';
import { CourseService } from '../../../core/services/course.service';
import { InstructorService } from '../../../core/services/instructor.service';
import { ToastService } from '../../../core/services/toast.service';
import { Course, InstructorCourseStats } from '../../../core/models';
import { ChartComponent } from '../../../shared/components/chart/chart.component';

const CATEGORIES = ['Web Development', 'Data Science', 'Design', 'Business', 'Marketing', 'Photography'];
const CHART_PALETTE = ['#8b5cf6', '#ec4899', '#f97316', '#06b6d4', '#10b981', '#f59e0b'];

@Component({
  selector: 'app-instructor-dashboard',
  standalone: true,
  imports: [ReactiveFormsModule, ChartComponent],
  templateUrl: './instructor-dashboard.component.html',
  styleUrl: './instructor-dashboard.component.scss',
})
export class InstructorDashboardComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly courseService = inject(CourseService);
  private readonly instructorService = inject(InstructorService);
  private readonly toast = inject(ToastService);

  protected readonly categories = CATEGORIES;

  readonly myCourses = signal<Course[]>([]);
  readonly stats = signal<InstructorCourseStats[]>([]);
  readonly isLoadingCourses = signal(true);
  readonly isCreatingCourse = signal(false);
  readonly isAddingLesson = signal(false);
  readonly selectedCourseId = signal<number | null>(null);
  readonly showCreateForm = signal(false);

  readonly courseForm = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    description: ['', [Validators.required, Validators.minLength(10)]],
    category: [CATEGORIES[0], [Validators.required]],
    price: [0, [Validators.required, Validators.min(0)]],
    thumbnailUrl: [''],
  });

  readonly lessonForm = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(2)]],
    content: ['', [Validators.required, Validators.minLength(5)]],
    videoUrl: [''],
    orderIndex: [1, [Validators.required, Validators.min(1)]],
  });

  enrollmentChartData: ChartConfiguration['data'] = { labels: [], datasets: [] };
  ratingChartData: ChartConfiguration['data'] = { labels: [], datasets: [] };

  protected readonly barChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
  };

  protected readonly doughnutChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'bottom' } },
  };

  ngOnInit(): void {
    this.loadDashboard();
  }

  toggleCreateForm(): void {
    this.showCreateForm.update((v) => !v);
  }

  createCourse(): void {
    if (this.courseForm.invalid) {
      this.courseForm.markAllAsTouched();
      return;
    }

    this.isCreatingCourse.set(true);
    const raw = this.courseForm.getRawValue();
    this.courseService
      .create({ ...raw, thumbnailUrl: raw.thumbnailUrl || undefined })
      .subscribe({
        next: (course) => {
          this.toast.success(`"${course.title}" was created.`);
          this.courseForm.reset({ title: '', description: '', category: CATEGORIES[0], price: 0, thumbnailUrl: '' });
          this.isCreatingCourse.set(false);
          this.showCreateForm.set(false);
          this.loadDashboard();
        },
        error: (err) => {
          this.isCreatingCourse.set(false);
          this.toast.error(err.error?.message ?? 'Could not create the course.');
        },
      });
  }

  selectCourseForLesson(courseId: number): void {
    this.selectedCourseId.set(courseId);
    this.lessonForm.patchValue({ orderIndex: this.nextOrderIndex(courseId) });
  }

  onCourseSelectChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.selectCourseForLesson(Number(value));
  }

  addLesson(): void {
    const courseId = this.selectedCourseId();
    if (!courseId || this.lessonForm.invalid) {
      this.lessonForm.markAllAsTouched();
      return;
    }

    this.isAddingLesson.set(true);
    const raw = this.lessonForm.getRawValue();
    this.courseService
      .addLesson(courseId, { ...raw, videoUrl: raw.videoUrl || undefined })
      .subscribe({
        next: () => {
          this.toast.success('Lesson added.');
          this.lessonForm.reset({ title: '', content: '', videoUrl: '', orderIndex: 1 });
          this.isAddingLesson.set(false);
          this.loadDashboard();
        },
        error: (err) => {
          this.isAddingLesson.set(false);
          this.toast.error(err.error?.message ?? 'Could not add the lesson.');
        },
      });
  }

  private nextOrderIndex(courseId: number): number {
    const course = this.myCourses().find((c) => c.id === courseId);
    if (!course || course.lessons.length === 0) {
      return 1;
    }
    return Math.max(...course.lessons.map((l) => l.orderIndex)) + 1;
  }

  private loadDashboard(): void {
    this.isLoadingCourses.set(true);
    this.instructorService.myCourses().subscribe({
      next: (courses) => {
        this.myCourses.set(courses);
        this.isLoadingCourses.set(false);
        if (courses.length > 0 && this.selectedCourseId() === null) {
          this.selectCourseForLesson(courses[0].id);
        }
      },
      error: () => this.isLoadingCourses.set(false),
    });

    this.instructorService.myDashboard().subscribe({
      next: (stats) => {
        this.stats.set(stats);
        this.buildCharts(stats);
      },
    });
  }

  private buildCharts(stats: InstructorCourseStats[]): void {
    const labels = stats.map((s) => s.courseTitle);

    // TODO: swap this for a real month-over-month series once the dashboard
    // endpoint exposes historical enrollment data -- right now it's a
    // snapshot per course, which is still useful but isn't a true "trend".
    this.enrollmentChartData = {
      labels,
      datasets: [
        {
          label: 'Enrollments',
          data: stats.map((s) => s.enrollmentCount),
          backgroundColor: '#8b5cf6',
          borderRadius: 6,
        },
      ],
    };

    this.ratingChartData = {
      labels,
      datasets: [
        {
          label: 'Average rating',
          data: stats.map((s) => s.averageRating),
          backgroundColor: labels.map((_, i) => CHART_PALETTE[i % CHART_PALETTE.length]),
          borderWidth: 0,
        },
      ],
    };
  }
}
