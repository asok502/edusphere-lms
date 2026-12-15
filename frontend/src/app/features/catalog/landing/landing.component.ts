import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CourseService } from '../../../core/services/course.service';
import { Course } from '../../../core/models';
import { CourseCardComponent } from '../../../shared/components/course-card/course-card.component';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, CourseCardComponent],
  templateUrl: './landing.component.html',
  styleUrl: './landing.component.scss',
})
export class LandingComponent implements OnInit {
  private readonly courseService = inject(CourseService);

  readonly featuredCourses = signal<Course[]>([]);
  readonly loadError = signal(false);

  protected readonly categories = [
    { name: 'Web Development', icon: 'code' },
    { name: 'Data Science', icon: 'chart' },
    { name: 'Design', icon: 'brush' },
    { name: 'Business', icon: 'briefcase' },
    { name: 'Marketing', icon: 'megaphone' },
    { name: 'Photography', icon: 'camera' },
  ];

  ngOnInit(): void {
    this.courseService.list({ page: 0, size: 6 }).subscribe({
      next: (res) => this.featuredCourses.set(res.content),
      error: () => this.loadError.set(true),
    });
  }
}
