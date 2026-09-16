import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';

@Component({
  selector: 'app-thousand',
  standalone: true,
  imports: [FormsModule, DecimalPipe],
  templateUrl: './thousand.html',
  styleUrl: './thousand.scss',
})
export class Thousand {
  squat = 0;
  bench = 0;
  deadlift = 0;

  private readonly lbToKg = 0.45359237;

  get totalLb(): number {
    return (this.squat || 0) + (this.bench || 0) + (this.deadlift || 0);
  }

  get totalKg(): number {
    return this.totalLb * this.lbToKg;
  }

  get inClub(): boolean {
    return this.totalLb >= 1000;
  }

  get remaining(): number {
    return Math.max(0, 1000 - this.totalLb);
  }
}
