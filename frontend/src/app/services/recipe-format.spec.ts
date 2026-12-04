import { formatAmount, formatQuantity, recipeArt } from './recipe-format';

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
  it('prefers the recipe’s own emoji and accent', () => {
    expect(
      recipeArt({
        type: 'juice',
        emoji: '🥬',
        accent: ['#000000', '#ffffff'],
        mainIngredients: ['Mango'],
      }),
    ).toEqual({ emoji: '🥬', accent: ['#000000', '#ffffff'] });
  });

  it('derives art from the first recognisable main ingredient', () => {
    expect(
      recipeArt({ type: 'smoothie', mainIngredients: ['Frozen mango chunks', 'Spinach'] }).emoji,
    ).toBe('🥭');
    expect(recipeArt({ type: 'juice', mainIngredients: ['Raw beetroots', 'Apple'] }).emoji).toBe(
      '🧃',
    );
  });

  it('skips base liquids like almond milk', () => {
    expect(
      recipeArt({
        type: 'smoothie',
        mainIngredients: ['Unsweetened almond milk', 'Frozen strawberries'],
      }).emoji,
    ).toBe('🍓');
  });

  it('falls back to a type default', () => {
    expect(recipeArt({ type: 'smoothie', mainIngredients: ['Mystery'] }).emoji).toBe('🥤');
    expect(recipeArt({ type: 'juice', ingredients: [] }).emoji).toBe('🧃');
  });
});
