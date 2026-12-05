import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Footer } from './footer';

describe('Footer', () => {
  afterEach(() => vi.useRealTimers());

  function render() {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Footer);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the brand lockup with an accessible home link and tagline', () => {
    const root = render();
    const home = root.querySelector('a[aria-label="Smoothiegin, home"]');
    expect(home?.getAttribute('href')).toBe('/');
    expect(home?.querySelector('app-logo')?.getAttribute('aria-label')).toBe('Smoothiegin');
    expect(root.querySelector('.footer-tag')?.textContent).toContain(
      'Berry-forward fuel for every training day',
    );
  });

  it('lists recipe, goal and placeholder links with filter URLs', () => {
    const root = render();
    const hrefs = Array.from(root.querySelectorAll('nav a')).reduce<Record<string, string>>(
      (acc, a) => ({ ...acc, [a.textContent!.trim()]: a.getAttribute('href')! }),
      {},
    );
    expect(hrefs['Recipes']).toBe('/recipes');
    expect(hrefs['Post-workout']).toBe('/recipes?goal=post-workout');
    expect(hrefs['Muscle gain']).toBe('/recipes?goal=muscle-gain');
    expect(hrefs['1000-lb Club']).toBe('/thousand');
    expect(hrefs['Shop']).toBe('/shop');
    expect(hrefs['Workout videos']).toBe('/videos');
  });

  it('labels each link group with its heading', () => {
    const root = render();
    const sections = root.querySelectorAll('nav section');
    expect(sections).toHaveLength(3);
    sections.forEach((section) => {
      const heading = root.querySelector(`#${section.getAttribute('aria-labelledby')}`);
      expect(heading?.textContent?.trim()).toBeTruthy();
    });
  });

  it('states that nutrition values are estimates, not medical advice', () => {
    expect(render().querySelector('.footer-note')?.textContent).toMatch(
      /estimates and not medical advice/,
    );
  });

  it('computes the copyright year in code', () => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2031-06-15T12:00:00Z'));
    expect(render().querySelector('.footer-copy')?.textContent).toContain('© 2031 Smoothiegin');
  });
});
