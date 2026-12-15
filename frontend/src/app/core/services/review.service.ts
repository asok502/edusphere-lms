import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CreateReviewRequest, Review } from '../models';

@Injectable({ providedIn: 'root' })
export class ReviewService {
  constructor(private readonly http: HttpClient) {}

  listForCourse(courseId: number): Observable<Review[]> {
    return this.http.get<Review[]>(`${environment.apiUrl}/courses/${courseId}/reviews`);
  }

  submit(courseId: number, request: CreateReviewRequest): Observable<Review> {
    return this.http.post<Review>(`${environment.apiUrl}/courses/${courseId}/reviews`, request);
  }
}
