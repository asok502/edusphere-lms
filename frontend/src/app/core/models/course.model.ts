export interface Lesson {
  id: number;
  title: string;
  content: string;
  videoUrl?: string;
  orderIndex: number;
}

export interface Course {
  id: number;
  title: string;
  description: string;
  category: string;
  price: number;
  thumbnailUrl?: string;
  instructorName: string;
  lessons: Lesson[];
  averageRating: number;
  enrollmentCount: number;
}

/** Shape returned by the paginated catalog endpoint (Spring's Page<T> wrapper). */
export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface CreateCourseRequest {
  title: string;
  description: string;
  category: string;
  price: number;
  thumbnailUrl?: string;
}

export interface CreateLessonRequest {
  title: string;
  content: string;
  videoUrl?: string;
  orderIndex: number;
}
