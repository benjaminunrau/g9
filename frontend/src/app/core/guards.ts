import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from './auth.service';
import { Role } from './models';

export const authGuard: CanActivateFn = () => {
  const router = inject(Router);
  return inject(AuthService)
    .ensureSession()
    .pipe(map((user) => (user ? true : router.createUrlTree(['/login']))));
};

export const roleGuard = (role: Role): CanActivateFn => () => {
  const router = inject(Router);
  return inject(AuthService)
    .ensureSession()
    .pipe(
      map((user) => {
        if (!user) {
          return router.createUrlTree(['/login']);
        }
        return user.role === role ? true : router.createUrlTree(['/dashboard']);
      }),
    );
};
