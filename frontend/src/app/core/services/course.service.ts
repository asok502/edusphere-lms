import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Course, CreateCourseRequest, CreateLessonRequest, Lesson, PagedResponse } from '../models';

export interface CourseSearchParams {
  category?: string;
  search?: string;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class CourseService {
  private readonly baseUrl = `${environment.apiUrl}/courses`;

  constructor(private readonly http: HttpClient) {}

  list(params: CourseSearchParams = {}): Observable<PagedResponse<Course>> {
    let httpParams = new HttpParams();
    if (params.category) {
      httpParams = httpParams.set('category', params.category);
    }
    if (params.search) {
      httpParams = httpParams.set('search', params.search);
    }
    httpParams = httpParams.set('page', params.page ?? 0);
    httpParams = httpParams.set('size', params.size ?? 9);

    return this.http.get<PagedResponse<Course>>(this.baseUrl, { params: httpParams });
  }

  getById(id: number): Observable<Course> {
    return this.http.get<Course>(`${this.baseUrl}/${id}`);
  }

  create(request: CreateCourseRequest): Observable<Course> {
    return this.http.post<Course>(this.baseUrl, request);
  }

  addLesson(courseId: number, request: CreateLessonRequest): Observable<Lesson> {
    return this.http.post<Lesson>(`${this.baseUrl}/${courseId}/lessons`, request);
  }

  enroll(courseId: number): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${courseId}/enroll`, {});
  }
}
