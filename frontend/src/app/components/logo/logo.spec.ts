import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Logo } from './logo';

@Component({
  imports: [Logo],
  template: `
    <app-logo id="full" />
    <app-logo id="mark" variant="mark" label="Smoothiegin mark" />
    <app-logo id="mono" tone="mono" [collapse]="true" />
  `,
})
class Host {}

describe('Logo', () => {
  function render() {
    const fixture = TestBed.createComponent(Host);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('exposes one accessible name and hides the decorative parts', () => {
    const logo = render().querySelector('#full') as HTMLElement;
    expect(logo.getAttribute('role')).toBe('img');
    expect(logo.getAttribute('aria-label')).toBe('Smoothiegin');
    expect(logo.querySelector('svg')?.getAttribute('aria-hidden')).toBe('true');
    expect(logo.querySelector('.wordmark')?.getAttribute('aria-hidden')).toBe('true');
  });

  it('renders the wordmark in the full lockup only', () => {
    const root = render();
    expect(root.querySelector('#full .wordmark')?.textContent).toBe('Smoothiegin');
    expect(root.querySelector('#mark .wordmark')).toBeNull();
    expect(root.querySelector('#mark svg')).not.toBeNull();
  });

  it('accepts a custom label', () => {
    expect(render().querySelector('#mark')?.getAttribute('aria-label')).toBe('Smoothiegin mark');
  });

  it('switches to the single-colour tone and collapse flag', () => {
    const root = render();
    expect(root.querySelector('#mono')?.classList).toContain('tone-mono');
    expect(root.querySelector('#mono')?.classList).toContain('collapse');
    expect(root.querySelector('#full')?.classList).not.toContain('tone-mono');
  });
});
