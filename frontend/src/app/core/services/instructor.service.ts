import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Course, InstructorCourseStats } from '../models';

@Injectable({ providedIn: 'root' })
export class InstructorService {
  constructor(private readonly http: HttpClient) {}

  myCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(`${environment.apiUrl}/instructors/me/courses`);
  }

  myDashboard(): Observable<InstructorCourseStats[]> {
    return this.http.get<InstructorCourseStats[]>(`${environment.apiUrl}/instructors/me/dashboard`);
  }
}
