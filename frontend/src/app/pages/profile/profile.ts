import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthApi } from '../../services/auth-api';
import { Auth, toAuthMessage } from '../../services/auth';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './profile.html',
  styleUrl: './profile.scss',
})
export class Profile implements OnInit {
  private readonly auth = inject(Auth);
  private readonly api = inject(AuthApi);
  private readonly router = inject(Router);

  displayName = '';
  dailyProteinGoal: number | null = null;
  dailyCalorieGoal: number | null = null;
  readonly email = signal('');
  readonly saving = signal(false);
  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const user = this.auth.user();
    if (user) {
      this.applyUser(user);
    }
    this.auth.refreshProfile().subscribe((profile) => {
      if (profile) {
        this.applyUser(profile);
        return;
      }
      if (!this.auth.isLoggedIn()) {
        void this.router.navigate(['/login'], {
          queryParams: { returnUrl: '/profile' },
        });
      }
    });
  }

  save(): void {
    this.saving.set(true);
    this.error.set(null);
    this.message.set(null);
    this.api
      .updateProfile({
        displayName: this.displayName.trim(),
        dailyProteinGoal: this.dailyProteinGoal,
        dailyCalorieGoal: this.dailyCalorieGoal,
      })
      .subscribe({
        next: (user) => {
          this.auth.setUser(user);
          this.applyUser(user);
          this.saving.set(false);
          this.message.set('Profile saved.');
        },
        error: (err: HttpErrorResponse) => {
          this.saving.set(false);
          this.error.set(toAuthMessage(err));
        },
      });
  }

  private applyUser(user: {
    email: string;
    displayName: string;
    dailyProteinGoal: number | null;
    dailyCalorieGoal: number | null;
  }): void {
    this.email.set(user.email);
    this.displayName = user.displayName;
    this.dailyProteinGoal = user.dailyProteinGoal;
    this.dailyCalorieGoal = user.dailyCalorieGoal;
  }
}
