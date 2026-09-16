import { Component } from '@angular/core';
import { ComingSoon } from './coming-soon';

@Component({
  selector: 'app-shop',
  standalone: true,
  imports: [ComingSoon],
  template: `<app-coming-soon
    title="Webshop"
    blurb="Gear, bottles, and SmoothieGin merch — placeholder for v0. Check back soon."
  />`,
})
export class Shop {}
