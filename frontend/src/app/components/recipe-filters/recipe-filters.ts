import { Component, computed, input, output } from '@angular/core';
import { IngredientOption, TagOption } from '../../models/recipe';
import {
  CALORIE_PRESETS,
  CaloriePreset,
  PREP_OPTIONS,
  RecipeQuery,
  TypeFilter,
  addIngredient,
  toggleValue,
  withChange,
} from '../../services/recipe-query';

/** The filter controls. Stateless: every interaction emits the next query. */
@Component({
  selector: 'app-recipe-filters',
  standalone: true,
  templateUrl: './recipe-filters.html',
  styleUrl: './recipe-filters.scss',
})
export class RecipeFilters {
  readonly query = input.required<RecipeQuery>();
  readonly tags = input<TagOption[]>([]);
  readonly ingredients = input<IngredientOption[]>([]);
  readonly queryChange = output<RecipeQuery>();

  readonly types: { value: TypeFilter; label: string }[] = [
    { value: 'all', label: 'All' },
    { value: 'juice', label: 'Juices' },
    { value: 'smoothie', label: 'Smoothies' },
  ];
  readonly prepOptions = PREP_OPTIONS;
  readonly caloriePresets = CALORIE_PRESETS;

  /** Options nobody uses are hidden, unless currently selected (e.g. from a shared link). */
  readonly dietary = computed(() => this.visible('dietary', this.query().dietary));
  readonly goals = computed(() => this.visible('health_goal', this.query().goals));
  readonly generalTags = computed(() => this.visible('general', this.query().tags));

  set(change: Partial<RecipeQuery>): void {
    this.queryChange.emit(withChange(this.query(), change));
  }

  toggle(field: 'dietary' | 'goals' | 'tags', slug: string): void {
    this.set({ [field]: toggleValue(this.query()[field], slug) });
  }

  addIngredient(list: 'include' | 'exclude', input: HTMLInputElement): void {
    const next = addIngredient(this.query(), list, input.value);
    input.value = '';
    if (next !== this.query()) {
      this.queryChange.emit(next);
    }
  }

  removeIngredient(list: 'include' | 'exclude', name: string): void {
    this.set({ [list]: this.query()[list].filter((n) => n !== name) });
  }

  isPreset(preset: CaloriePreset): boolean {
    const q = this.query();
    return q.minCalories === preset.min && q.maxCalories === preset.max;
  }

  togglePreset(preset: CaloriePreset): void {
    this.set(
      this.isPreset(preset)
        ? { minCalories: null, maxCalories: null }
        : { minCalories: preset.min, maxCalories: preset.max },
    );
  }

  setCalories(field: 'minCalories' | 'maxCalories', raw: string): void {
    const value = raw.trim() === '' ? null : Math.max(0, Math.round(Number(raw)));
    this.set({ [field]: value === null || Number.isNaN(value) ? null : value });
  }

  private visible(kind: TagOption['kind'], selected: string[]): TagOption[] {
    return this.tags().filter(
      (t) => t.kind === kind && (t.recipeCount > 0 || selected.includes(t.slug)),
    );
  }
}
