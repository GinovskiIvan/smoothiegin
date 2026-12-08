import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { Auth } from '../services/auth';
import { Favorites } from '../services/favorites';

const GUARDED_PREFIXES = ['/profile', '/favorites'];

export function isAuthCredentialRequest(url: string): boolean {
  return url.includes('/api/auth/login') || url.includes('/api/auth/signup');
}

export function isGuardedAppUrl(url: string): boolean {
  const path = url.split('?')[0] || '';
  return GUARDED_PREFIXES.some((prefix) => path === prefix || path.startsWith(`${prefix}/`));
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(Auth);
  const favorites = inject(Favorites);
  const router = inject(Router);
  const token = auth.token();

  const outgoing =
    token && req.url.includes('/api/')
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

  return next(outgoing).pipe(
    catchError((err: unknown) => {
      if (shouldClearSession(err, outgoing)) {
        auth.logout();
        favorites.reset();
        const current = router.url;
        if (isGuardedAppUrl(current)) {
          void router.navigate(['/login'], { queryParams: { returnUrl: current } });
        }
      }
      return throwError(() => err);
    }),
  );
};

function shouldClearSession(err: unknown, req: HttpRequest<unknown>): boolean {
  if (!(err instanceof HttpErrorResponse) || err.status !== 401) {
    return false;
  }
  if (isAuthCredentialRequest(req.url)) {
    return false;
  }
  return req.headers.has('Authorization') || req.url.includes('/api/me');
}
