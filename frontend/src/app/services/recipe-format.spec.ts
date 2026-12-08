import {
  formatAmount,
  formatGrams,
  formatQuantity,
  macroSplit,
  proteinMeter,
  recipeArt,
} from './recipe-format';

describe('formatQuantity', () => {
  it.each([
    [1, '1'],
    [150, '150'],
    [0.5, '½'],
    [0.25, '¼'],
    [0.75, '¾'],
    [0.333, '⅓'],
    [0.667, '⅔'],
    [1.5, '1½'],
    [2.25, '2¼'],
    [0.4, '0.4'],
    [1.125, '1⅛'],
  ])('%s -> %s', (input, expected) => {
    expect(formatQuantity(input)).toBe(expected);
  });

  it('renders nothing for missing quantities', () => {
    expect(formatQuantity(null)).toBe('');
    expect(formatQuantity(0)).toBe('');
  });
});

describe('formatAmount', () => {
  it('joins quantity and unit', () => {
    expect(formatAmount({ quantity: 0.5, unit: 'cup' })).toBe('½ cup');
    expect(formatAmount({ quantity: 2, unit: null })).toBe('2');
    expect(formatAmount({ quantity: null, unit: 'pinch' })).toBe('pinch');
  });
});

describe('recipeArt', () => {
  it('prefers the recipe’s own emoji and accent, with a photo from ingredients', () => {
    expect(
      recipeArt({
        type: 'juice',
        emoji: '🥬',
        accent: ['#000000', '#ffffff'],
        mainIngredients: ['Mango'],
      }),
    ).toEqual({
      emoji: '🥬',
      image: '/images/drinks/drink-tropical.jpg',
      accent: ['#000000', '#ffffff'],
    });
  });

  it('derives photo and emoji from the first recognisable main ingredient', () => {
    const mango = recipeArt({
      type: 'smoothie',
      mainIngredients: ['Frozen mango chunks', 'Spinach'],
    });
    expect(mango.emoji).toBe('🥭');
    expect(mango.image).toBe('/images/drinks/drink-tropical.jpg');
    const beet = recipeArt({ type: 'juice', mainIngredients: ['Raw beetroots', 'Apple'] });
    expect(beet.emoji).toBe('🧃');
    expect(beet.image).toBe('/images/drinks/drink-beet.jpg');
  });

  it('skips base liquids like almond milk', () => {
    const art = recipeArt({
      type: 'smoothie',
      mainIngredients: ['Unsweetened almond milk', 'Frozen strawberries'],
    });
    expect(art.emoji).toBe('🍓');
    expect(art.image).toBe('/images/drinks/drink-berry-red.jpg');
  });

  it('falls back to a type default photo', () => {
    expect(recipeArt({ type: 'smoothie', mainIngredients: ['Mystery'] }).image).toBe(
      '/images/drinks/drink-smoothie.jpg',
    );
    expect(recipeArt({ type: 'juice', ingredients: [] }).image).toBe(
      '/images/drinks/drink-juice.jpg',
    );
  });
});

describe('formatGrams', () => {
  it.each([
    [16, '16'],
    [16.04, '16'],
    [2.5, '2.5'],
    [0, '0'],
  ])('%s -> %s', (input, expected) => {
    expect(formatGrams(input)).toBe(expected);
  });

  it('is null for missing values', () => {
    expect(formatGrams(null)).toBeNull();
    expect(formatGrams(undefined)).toBeNull();
  });
});

describe('proteinMeter', () => {
  it('scales to the meter maximum and caps at 100', () => {
    expect(proteinMeter(20)).toBe(50);
    expect(proteinMeter(40)).toBe(100);
    expect(proteinMeter(65)).toBe(100);
  });

  it('is empty without protein', () => {
    expect(proteinMeter(null)).toBe(0);
    expect(proteinMeter(0)).toBe(0);
  });
});

describe('macroSplit', () => {
  it('weights calories per gram: 4 for protein and carbs, 9 for fat', () => {
    const split = macroSplit({ proteinG: 25, carbsG: 30, fatG: 10 });
    // 100 + 120 + 90 = 310 kcal
    expect(split.map((s) => [s.key, s.percent])).toEqual([
      ['protein', 32],
      ['carbs', 39],
      ['fat', 29],
    ]);
  });

  it('is empty when a macro is unknown or everything is zero', () => {
    expect(macroSplit({ proteinG: 10, carbsG: null, fatG: 2 })).toEqual([]);
    expect(macroSplit({ proteinG: 0, carbsG: 0, fatG: 0 })).toEqual([]);
  });
});
