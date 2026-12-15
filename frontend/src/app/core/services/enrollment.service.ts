import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Enrollment, ProgressUpdateRequest } from '../models';

@Injectable({ providedIn: 'root' })
export class EnrollmentService {
  constructor(private readonly http: HttpClient) {}

  myEnrollments(): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${environment.apiUrl}/students/me/enrollments`);
  }

  updateProgress(enrollmentId: number, update: ProgressUpdateRequest): Observable<Enrollment> {
    return this.http.patch<Enrollment>(`${environment.apiUrl}/enrollments/${enrollmentId}/progress`, update);
  }
}
