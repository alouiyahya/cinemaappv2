import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../services/auth.service';

/**
 * JwtInterceptor — Angular HTTP interceptor that attaches the JWT token
 * (or Basic auth credentials) to outgoing API requests.
 *
 * Registered in app.module.ts via the HTTP_INTERCEPTORS multi-provider.
 * Since the backend currently uses form-based auth and the /api/** endpoints
 * are permitAll(), this interceptor prepares the architecture for when
 * JWT authentication is added to the backend.
 */
@Injectable()
export class JwtInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService) {}

  intercept(
    request: HttpRequest<unknown>,
    next: HttpHandler
  ): Observable<HttpEvent<unknown>> {
    const token: string | null = this.authService.getToken();

    if (token) {
      // Clone the request and add the Authorization header
      const clonedRequest: HttpRequest<unknown> = request.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
      return next.handle(clonedRequest);
    }

    // No token — pass the request through unchanged
    return next.handle(request);
  }
}
