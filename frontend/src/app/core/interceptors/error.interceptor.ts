import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';

/**
 * Convertit les erreurs HTTP (dont le corps JSON standard produit par
 * ApiExceptionHandler cote backend) en un message lisible affiche via snackbar.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snackBar = inject(MatSnackBar);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const message = error.error?.message || defaultMessageFor(error.status);
      snackBar.open(message, 'Fermer', { duration: 4000 });
      return throwError(() => error);
    }),
  );
};

function defaultMessageFor(status: number): string {
  switch (status) {
    case 0:
      return 'Impossible de contacter le serveur. Verifiez que le backend est demarre.';
    case 404:
      return 'Ressource introuvable.';
    case 409:
      return 'Cette operation entre en conflit avec des donnees existantes.';
    default:
      return 'Une erreur est survenue.';
  }
}
