import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Component } from '@angular/core';
import { authGuard } from './auth.guard';
import { Auth } from '../services/auth';

@Component({ standalone: true, template: 'private' })
class PrivatePage {}

@Component({ standalone: true, template: 'login' })
class LoginPage {}

describe('authGuard', () => {
  it('redirects anonymous users to login with returnUrl', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'profile', component: PrivatePage, canActivate: [authGuard] },
          { path: 'login', component: LoginPage },
        ]),
        {
          provide: Auth,
          useValue: { isLoggedIn: () => false },
        },
      ],
    });

    const harness = await RouterTestingHarness.create('/');
    await harness.navigateByUrl('/profile');
    expect(TestBed.inject(Router).url).toContain('/login');
    expect(TestBed.inject(Router).url).toContain('returnUrl');
  });

  it('allows signed-in users through', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'profile', component: PrivatePage, canActivate: [authGuard] }]),
        {
          provide: Auth,
          useValue: { isLoggedIn: () => true },
        },
      ],
    });

    const harness = await RouterTestingHarness.create('/profile');
    expect(harness.routeNativeElement?.textContent).toContain('private');
  });
});
