import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { debounceTime, distinctUntilChanged } from 'rxjs';
import { CourseService } from '../../../core/services/course.service';
import { Course } from '../../../core/models';
import { CourseCardComponent } from '../../../shared/components/course-card/course-card.component';

const CATEGORIES = ['Web Development', 'Data Science', 'Design', 'Business', 'Marketing', 'Photography'];
const PAGE_SIZE = 9;

@Component({
  selector: 'app-course-list',
  standalone: true,
  imports: [ReactiveFormsModule, CourseCardComponent],
  templateUrl: './course-list.component.html',
  styleUrl: './course-list.component.scss',
})
export class CourseListComponent implements OnInit {
  private readonly courseService = inject(CourseService);
  private readonly route = inject(ActivatedRoute);

  protected readonly categories = CATEGORIES;
  readonly searchControl = new FormControl('', { nonNullable: true });
  readonly selectedCategory = signal('');
  readonly currentPage = signal(0);
  readonly totalPages = signal(0);
  readonly totalResults = signal(0);
  readonly courses = signal<Course[]>([]);
  readonly isLoading = signal(true);

  ngOnInit(): void {
    const queryParams = this.route.snapshot.queryParamMap;
    this.searchControl.setValue(queryParams.get('search') ?? '', { emitEvent: false });
    this.selectedCategory.set(queryParams.get('category') ?? '');

    this.searchControl.valueChanges.pipe(debounceTime(350), distinctUntilChanged()).subscribe(() => {
      this.currentPage.set(0);
      this.fetchCourses();
    });

    this.fetchCourses();
  }

  onCategoryChange(category: string): void {
    this.selectedCategory.set(category);
    this.currentPage.set(0);
    this.fetchCourses();
  }

  onCategorySelectChange(event: Event): void {
    this.onCategoryChange((event.target as HTMLSelectElement).value);
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages()) {
      return;
    }
    this.currentPage.set(page);
    this.fetchCourses();
  }

  private fetchCourses(): void {
    this.isLoading.set(true);
    this.courseService
      .list({
        search: this.searchControl.value || undefined,
        category: this.selectedCategory() || undefined,
        page: this.currentPage(),
        size: PAGE_SIZE,
      })
      .subscribe({
        next: (res) => {
          this.courses.set(res.content);
          this.totalPages.set(res.totalPages);
          this.totalResults.set(res.totalElements);
          this.isLoading.set(false);
        },
        error: () => {
          this.courses.set([]);
          this.isLoading.set(false);
        },
      });
  }
}
