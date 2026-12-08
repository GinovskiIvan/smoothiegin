import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Auth, toAuthMessage } from '../../services/auth';
import { Favorites } from '../../services/favorites';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './signup.html',
  styleUrl: './signup.scss',
})
export class Signup {
  private readonly auth = inject(Auth);
  private readonly favorites = inject(Favorites);
  private readonly router = inject(Router);
  readonly route = inject(ActivatedRoute);

  email = '';
  password = '';
  displayName = '';
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  submit(): void {
    this.error.set(null);
    this.submitting.set(true);
    this.auth
      .signup({
        email: this.email.trim(),
        password: this.password,
        displayName: this.displayName.trim(),
      })
      .subscribe({
        next: () => {
          this.favorites.reset();
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/profile';
          void this.router.navigateByUrl(returnUrl);
        },
        error: (err: HttpErrorResponse) => {
          this.submitting.set(false);
          this.error.set(toAuthMessage(err));
        },
      });
  }
}
