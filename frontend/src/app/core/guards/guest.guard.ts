import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * Keeps an already-logged-in user off the login/register screens (back
 * button, a bookmarked link, or typing the URL directly) by bouncing them
 * straight to the workspace their role actually uses.
 */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.isLoggedIn) {
    return true;
  }

  return router.createUrlTree([auth.hasRole('INSTRUCTOR') ? '/instructor' : '/learning']);
};
