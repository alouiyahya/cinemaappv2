import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { JwtInterceptor } from './interceptors/jwt.interceptor';

// Components
import { FilmListComponent } from './components/film-list/film-list.component';
import { FilmItemComponent } from './components/film-item/film-item.component';
import { FilmDetailComponent } from './components/film-detail/film-detail.component';
import { SeanceListComponent } from './components/seance-list/seance-list.component';
import { RatingFormComponent } from './components/rating-form/rating-form.component';
import { AuthComponent } from './components/auth/auth.component';
import { ProfileComponent } from './components/profile/profile.component';
import { ToastComponent } from './components/toast/toast.component';
import { LoadingSpinnerComponent } from './components/loading-spinner/loading-spinner.component';

// Guards
import { AuthGuard } from './guards/auth.guard';
import { AdminGuard } from './guards/admin.guard';

/**
 * AppModule — the root NgModule that configures the Angular application.
 *
 * Imports:
 * - BrowserModule: provides browser-specific services (DOM rendering, sanitization)
 * - AppRoutingModule: sets up client-side routing via RouterModule.forRoot(routes)
 * - FormsModule: enables template-driven forms and two-way data binding via [(ngModel)]
 * - HttpClientModule: enables asynchronous HTTP client requests via HttpClient
 *
 * The JwtInterceptor is registered as an HTTP_INTERCEPTORS multi-provider
 * to attach authentication tokens to outgoing API requests.
 */
@NgModule({
  declarations: [
    AppComponent,
    FilmListComponent,
    FilmItemComponent,
    FilmDetailComponent,
    SeanceListComponent,
    RatingFormComponent,
    AuthComponent,
    ProfileComponent,
    ToastComponent,
    LoadingSpinnerComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    HttpClientModule
  ],
  providers: [
    AuthGuard,
    AdminGuard,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: JwtInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}
