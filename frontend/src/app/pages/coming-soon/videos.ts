import { Component } from '@angular/core';
import { ComingSoon } from './coming-soon';

@Component({
  selector: 'app-videos',
  standalone: true,
  imports: [ComingSoon],
  template: `<app-coming-soon
    title="Workout videos"
    blurb="Short, high-energy training sessions — placeholder for v0. Coming next."
  />`,
})
export class Videos {}
