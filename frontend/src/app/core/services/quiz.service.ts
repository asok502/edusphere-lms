import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Quiz, QuizResult, QuizSubmission } from '../models';

@Injectable({ providedIn: 'root' })
export class QuizService {
  constructor(private readonly http: HttpClient) {}

  getForCourse(courseId: number): Observable<Quiz> {
    return this.http.get<Quiz>(`${environment.apiUrl}/courses/${courseId}/quiz`);
  }

  submit(quizId: number, submission: QuizSubmission): Observable<QuizResult> {
    return this.http.post<QuizResult>(`${environment.apiUrl}/quizzes/${quizId}/submit`, submission);
  }
}
