import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MealPlanPage } from './meal-plan';

describe('MealPlanPage', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MealPlanPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('posts targets and shows plan slots', () => {
    const fixture = TestBed.createComponent(MealPlanPage);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();

    const page = fixture.componentInstance;
    page.proteinTargetG = 40;
    page.calorieTarget = 800;
    page.mealsPerDay = 2;
    page.days = 1;
    page.generate();

    const req = http.expectOne(
      (r) => r.url.includes('/api/meal-plans/generate') && r.method === 'POST',
    );
    expect(req.request.body.proteinTargetG).toBe(40);
    req.flush({
      days: 1,
      mealsPerDay: 2,
      slots: [
        {
          day: 1,
          mealIndex: 1,
          recipeId: 1,
          slug: 'peanut-power-smoothie',
          name: 'Peanut Power Smoothie',
          proteinG: 35,
          calories: 420,
          estimatedCostCents: 300,
        },
      ],
      totals: { proteinG: 35, calories: 420, estimatedCostCents: 300, slotCount: 1 },
      conflictNotes: ['protein: short demo note'],
    });
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Peanut Power Smoothie');
    expect(text).toContain('protein: short demo note');
    http.verify();
  });
});
