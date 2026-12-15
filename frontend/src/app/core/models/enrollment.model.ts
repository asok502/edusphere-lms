import { Course } from './course.model';

export interface Enrollment {
  id: number;
  course: Course;
  progressPercent: number;
  completed: boolean;
}

export interface ProgressUpdateRequest {
  progressPercent: number;
  completed: boolean;
}
