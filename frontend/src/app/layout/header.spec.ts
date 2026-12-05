import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Header } from './header';

describe('Header', () => {
  it('links the logo to home with an accessible name', () => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Header);
    fixture.detectChanges();
    const brand = (fixture.nativeElement as HTMLElement).querySelector('a.brand');
    expect(brand?.getAttribute('href')).toBe('/');
    expect(brand?.getAttribute('aria-label')).toBe('Smoothiegin, home');
    expect(brand?.querySelector('app-logo.collapse')).not.toBeNull();
  });
});
