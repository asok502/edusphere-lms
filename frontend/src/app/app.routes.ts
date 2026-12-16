import { Routes } from '@angular/router';
import { instructorGuard, studentGuard } from './core/guards/role.guard';
import { guestGuard } from './core/guards/guest.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./features/catalog/landing/landing.component').then((m) => m.LandingComponent),
    title: 'EduSphere - Learn without limits',
  },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent),
    title: 'Log in - EduSphere',
  },
  {
    path: 'register',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/register/register.component').then((m) => m.RegisterComponent),
    title: 'Create an account - EduSphere',
  },
  {
    path: 'courses',
    loadComponent: () =>
      import('./features/catalog/course-list/course-list.component').then((m) => m.CourseListComponent),
    title: 'Browse Courses - EduSphere',
  },
  {
    path: 'courses/:id',
    loadComponent: () =>
      import('./features/catalog/course-detail/course-detail.component').then((m) => m.CourseDetailComponent),
    title: 'Course Details - EduSphere',
  },
  {
    path: 'learning',
    canActivate: [studentGuard],
    loadComponent: () =>
      import('./features/learning/my-learning/my-learning.component').then((m) => m.MyLearningComponent),
    title: 'My Learning - EduSphere',
  },
  {
    path: 'learning/:courseId/lessons/:lessonId',
    canActivate: [studentGuard],
    loadComponent: () =>
      import('./features/learning/lesson-viewer/lesson-viewer.component').then((m) => m.LessonViewerComponent),
    title: 'Lesson - EduSphere',
  },
  {
    path: 'learning/:courseId/quiz',
    canActivate: [studentGuard],
    loadComponent: () => import('./features/learning/quiz/quiz.component').then((m) => m.QuizComponent),
    title: 'Quiz - EduSphere',
  },
  {
    path: 'instructor',
    canActivate: [instructorGuard],
    loadComponent: () =>
      import('./features/instructor/dashboard/instructor-dashboard.component').then(
        (m) => m.InstructorDashboardComponent,
      ),
    title: 'Instructor Dashboard - EduSphere',
  },
  {
    path: '**',
    loadComponent: () => import('./not-found/not-found.component').then((m) => m.NotFoundComponent),
    title: 'Page not found - EduSphere',
  },
];
