import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { UserRole } from '../models';

/**
 * Factory for a role-scoped guard, e.g. `canActivate: [roleGuard('INSTRUCTOR')]`.
 * Redirects anonymous users to /login and authenticated users with the wrong
 * role back to the homepage rather than exposing a blank/forbidden screen.
 */
export function roleGuard(requiredRole: UserRole): CanActivateFn {
  return (route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.isLoggedIn) {
      return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
    }

    if (!auth.hasRole(requiredRole)) {
      return router.createUrlTree(['/']);
    }

    return true;
  };
}

export const studentGuard: CanActivateFn = roleGuard('STUDENT');
export const instructorGuard: CanActivateFn = roleGuard('INSTRUCTOR');
