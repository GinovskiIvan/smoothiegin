import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Home } from './home';

describe('Home', () => {
  function render() {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Home);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows a brand-led hero with one headline, short lead, and CTA group', () => {
    const root = render();
    const hero = root.querySelector('.hero');
    expect(hero).toBeTruthy();
    expect(hero?.querySelector('app-logo')).toBeTruthy();
    expect(hero?.querySelectorAll('h1')).toHaveLength(1);
    expect(hero?.querySelector('.lead')?.textContent?.trim().length).toBeGreaterThan(0);
    expect(hero?.querySelector('.lead')?.textContent?.trim().length).toBeLessThan(120);
    const actions = hero?.querySelectorAll('.hero-actions a') ?? [];
    expect(actions.length).toBe(2);
    expect(actions[0].getAttribute('href')).toBe('/recipes');
    expect(actions[1].getAttribute('href')).toBe('/thousand');
    expect(hero?.querySelector('.hero-visual')).toBeTruthy();
  });

  it('avoids dense goal cards, macro strips, and numbered pillars', () => {
    const root = render();
    expect(root.querySelector('.goals')).toBeNull();
    expect(root.querySelector('.macro-strip')).toBeNull();
    expect(root.querySelectorAll('.pillar-card')).toHaveLength(0);
    expect(root.querySelector('.coming')).toBeNull();
  });

  it('offers two quiet destination links under the hero', () => {
    const root = render();
    const paths = root.querySelectorAll('.explore a.path');
    expect(paths).toHaveLength(2);
    expect(paths[0].getAttribute('href')).toBe('/recipes');
    expect(paths[1].getAttribute('href')).toBe('/thousand');
    paths.forEach((path) => {
      expect(path.querySelector('.path-title')).toBeTruthy();
      expect(path.querySelector('.path-hint')).toBeTruthy();
    });
  });
});
