import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { Auth } from '../services/auth';
import { Favorites } from '../services/favorites';
import { Header } from './header';

describe('Header', () => {
  it('links the logo to home with an accessible name', () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: Auth,
          useValue: {
            isLoggedIn: () => false,
            user: () => null,
            logout: () => undefined,
          },
        },
        {
          provide: Favorites,
          useValue: { ensureLoaded: () => of([]), reset: () => undefined },
        },
      ],
    });
    const fixture = TestBed.createComponent(Header);
    fixture.detectChanges();
    const brand = (fixture.nativeElement as HTMLElement).querySelector('a.brand');
    expect(brand?.getAttribute('href')).toBe('/');
    expect(brand?.getAttribute('aria-label')).toBe('Smoothiegin, home');
    expect(brand?.querySelector('app-logo.collapse')).not.toBeNull();
    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Log in');
    expect(text).toContain('Sign up');
  });
});
