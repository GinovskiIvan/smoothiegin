import { NgTemplateOutlet } from '@angular/common';
import {
  Component,
  DestroyRef,
  ElementRef,
  computed,
  effect,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { IngredientOption, TagOption } from '../../models/recipe';
import {
  CALORIE_PRESETS,
  CaloriePreset,
  DEFAULT_QUERY,
  PREP_OPTIONS,
  RecipeQuery,
  SORT_OPTIONS,
  TypeFilter,
  addIngredient,
  toggleValue,
  withChange,
} from '../../services/recipe-query';

type Menu = 'dietary' | 'goals' | 'more';

const DESKTOP_QUERY = '(min-width: 960px)';

/**
 * The filter bar across the top of the recipe list. On desktop: search, a type switch and
 * dropdowns. On phones: a search row plus a "Filters" button that opens a full-screen sheet.
 * Stateless with regard to the query: every interaction emits the next query.
 */
@Component({
  selector: 'app-recipe-filters',
  standalone: true,
  imports: [NgTemplateOutlet],
  templateUrl: './recipe-filters.html',
  styleUrl: './recipe-filters.scss',
  host: {
    '(document:click)': 'onDocumentClick($event)',
    '(document:keydown.escape)': 'closeAll()',
  },
})
export class RecipeFilters {
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  readonly query = input.required<RecipeQuery>();
  readonly tags = input<TagOption[]>([]);
  readonly ingredients = input<IngredientOption[]>([]);
  readonly searchText = input('');
  /** Total matches for the current query, shown on the phone sheet's confirm button. */
  readonly resultCount = input<number | null>(null);

  readonly queryChange = output<RecipeQuery>();
  readonly searchChange = output<string>();
  readonly clearAll = output<void>();

  readonly types: { value: TypeFilter; label: string }[] = [
    { value: 'all', label: 'All' },
    { value: 'juice', label: 'Juices' },
    { value: 'smoothie', label: 'Smoothies' },
  ];
  readonly prepOptions = PREP_OPTIONS;
  readonly caloriePresets = CALORIE_PRESETS;
  readonly sortOptions = SORT_OPTIONS;
  readonly sortChanged = computed(() => this.query().sort !== DEFAULT_QUERY.sort);

  readonly openMenu = signal<Menu | null>(null);
  readonly sheetOpen = signal(false);
  readonly desktop = signal(true);

  /** Options nobody uses are hidden, unless currently selected (e.g. from a shared link). */
  readonly dietary = computed(() => this.visible('dietary', this.query().dietary));
  readonly goals = computed(() => this.visible('health_goal', this.query().goals));
  readonly generalTags = computed(() => this.visible('general', this.query().tags));

  /** Filters behind the "More filters" button (everything except type, dietary and goals). */
  readonly moreCount = computed(() => {
    const q = this.query();
    return (
      q.include.length +
      q.exclude.length +
      q.tags.length +
      (q.maxPrepMinutes === null ? 0 : 1) +
      (q.minCalories === null && q.maxCalories === null ? 0 : 1)
    );
  });
  readonly totalCount = computed(() => {
    const q = this.query();
    return (q.type === 'all' ? 0 : 1) + q.dietary.length + q.goals.length + this.moreCount();
  });

  constructor() {
    const media = typeof matchMedia === 'function' ? matchMedia(DESKTOP_QUERY) : null;
    if (media) {
      this.desktop.set(media.matches);
      const onChange = (e: MediaQueryListEvent) => {
        this.desktop.set(e.matches);
        this.closeAll();
      };
      media.addEventListener('change', onChange);
      inject(DestroyRef).onDestroy(() => media.removeEventListener('change', onChange));
    }

    effect((onCleanup) => {
      if (this.sheetOpen()) {
        const previous = document.body.style.overflow;
        document.body.style.overflow = 'hidden';
        onCleanup(() => (document.body.style.overflow = previous));
      }
    });
  }

  set(change: Partial<RecipeQuery>): void {
    this.queryChange.emit(withChange(this.query(), change));
  }

  toggle(field: 'dietary' | 'goals' | 'tags', slug: string): void {
    this.set({ [field]: toggleValue(this.query()[field], slug) });
  }

  isSelected(field: 'dietary' | 'goals' | 'tags', slug: string): boolean {
    return this.query()[field].includes(slug);
  }

  setSort(value: string): void {
    const sort = this.sortOptions.find((o) => o.value === value)?.value;
    if (sort) {
      this.set({ sort });
    }
  }

  toggleMenu(menu: Menu): void {
    this.openMenu.update((current) => (current === menu ? null : menu));
  }

  closeAll(): void {
    this.openMenu.set(null);
    this.sheetOpen.set(false);
  }

  onDocumentClick(event: Event): void {
    if (this.openMenu() && !this.host.nativeElement.contains(event.target as Node)) {
      this.openMenu.set(null);
    }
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
