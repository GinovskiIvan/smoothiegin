#!/usr/bin/env node

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const RECIPES_PATH = path.join(__dirname, 'recipes.json');
const EXISTING_FRONTEND_PATH = path.resolve(
  __dirname,
  '../frontend/src/app/data/recipes.ts'
);

const ALLOWED_TYPES = new Set(['juice', 'smoothie']);

const ALLOWED_CATEGORIES = new Set([
  'fruit',
  'vegetable',
  'leafy-green',
  'liquid',
  'protein',
  'healthy-fat',
  'grain',
  'sweetener',
  'spice-herb',
  'booster',
]);

const ALLOWED_UNITS = new Set([
  'cup',
  'tbsp',
  'tsp',
  'oz',
  'ml',
  'g',
  'small',
  'medium',
  'large',
  'whole',
  'piece',
  'slice',
  'stalk',
  'leaf',
  'handful',
  'sprig',
  'scoop',
  'pinch',
  'cm',
  'inch',
  'shot',
  'cube',
  'wedge',
  'head',
  'bunch',
]);

const ALLOWED_DIETARY = new Set([
  'vegan',
  'dairy-free',
  'gluten-free',
  'nut-free',
  'low-sugar',
  'high-protein',
  'no-added-sugar',
]);

const ALLOWED_TAGS = new Set([
  'anti-inflammatory',
  'antioxidant',
  'breakfast',
  'digestion',
  'energy',
  'fruit',
  'green',
  'heart-health',
  'hydration',
  'immunity',
  'post-workout',
  'pre-workout',
  'protein',
  'seasonal',
  'skin',
  'weight-management',
  'muscle-gain',
  'recovery',
  'meal-replacement',
  'cutting',
]);

// Fitness goal tags carry measurable expectations, checked against nutrition below.
const FITNESS_RULES = {
  'muscle-gain': { minCalories: 400, minProteinG: 25 },
  cutting: { maxCalories: 300, minProteinG: 20 },
  'meal-replacement': { minCalories: 300, maxCalories: 750, minProteinG: 20, minFiberG: 5 },
};

const MEDICAL_CLAIM_REGEX =
  /\b(cure|cures|cured|treat|treats|treated|prevent|prevents|prevented|heal|heals|healed|diagnose|remedy|prescription|miracle|cancer|diabetes|disease|illness|lower blood pressure|lowers blood pressure|lower cholesterol|lowers cholesterol)\b/i;

const KEBAB_CASE_REGEX = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

const DAIRY_REGEX =
  /\b(greek yogurt|plain yogurt|whole-milk yogurt|low-fat.*yogurt|nonfat.*yogurt|kefir|skyr|cow'?s milk|whole milk|skim milk|low-fat milk|nonfat milk|nonfat dry milk|cottage cheese|whey|casein|collagen)\b/i;

const PLANT_DAIRY_EXCEPTIONS =
  /\b(coconut|soy|almond|oat|cashew|plant-based|dairy-free)\b/i;

const NUT_REGEX =
  /\b(almond|almonds|cashew|cashews|walnut|walnuts|peanut|peanuts|pistachio|pistachios|pecan|pecans|hazelnut|hazelnuts)\b/i;

function fail(errors) {
  console.error(`\nValidation FAILED with ${errors.length} error(s):\n`);
  for (const err of errors) {
    console.error(`  - ${err}`);
  }
  process.exit(1);
}

function main() {
  if (!fs.existsSync(RECIPES_PATH)) {
    fail([`Missing file: ${RECIPES_PATH}`]);
  }

  let recipes;
  try {
    recipes = JSON.parse(fs.readFileSync(RECIPES_PATH, 'utf8'));
  } catch (err) {
    fail([`Invalid JSON in recipes.json: ${err.message}`]);
  }

  const errors = [];

  if (!Array.isArray(recipes)) {
    fail(['recipes.json root must be a JSON array']);
  }

  if (recipes.length < 150) {
    errors.push(`Expected at least 150 recipes, found ${recipes.length}`);
  }

  const seenSlugs = new Set();
  const seenNames = new Set();
  const typeCounts = { smoothie: 0, juice: 0 };
  const tagCounts = {};
  const dietaryCounts = {};
  const ingredientCategories = new Map();

  recipes.forEach((r, idx) => {
    const label = `[#${idx} ${r?.slug || r?.name || 'unknown'}]`;

    if (!r || typeof r !== 'object' || Array.isArray(r)) {
      errors.push(`${label} Recipe must be an object`);
      return;
    }

    // slug
    if (typeof r.slug !== 'string' || !KEBAB_CASE_REGEX.test(r.slug)) {
      errors.push(`${label} Invalid or missing kebab-case slug: ${r.slug}`);
    } else if (seenSlugs.has(r.slug)) {
      errors.push(`${label} Duplicate slug: ${r.slug}`);
    } else {
      seenSlugs.add(r.slug);
    }

    // name
    if (typeof r.name !== 'string' || r.name.trim().length < 3) {
      errors.push(`${label} Invalid or missing name`);
    } else {
      const normalized = r.name.trim().toLowerCase();
      if (seenNames.has(normalized)) {
        errors.push(`${label} Duplicate recipe name: ${r.name}`);
      }
      seenNames.add(normalized);
    }

    // type
    if (!ALLOWED_TYPES.has(r.type)) {
      errors.push(`${label} Invalid type "${r.type}" (expected juice|smoothie)`);
    } else {
      typeCounts[r.type] += 1;
    }

    // description
    if (typeof r.description !== 'string' || r.description.trim().length < 20) {
      errors.push(`${label} Description must be at least 20 characters`);
    }

    // prepMinutes & servings
    if (!Number.isInteger(r.prepMinutes) || r.prepMinutes < 1 || r.prepMinutes > 90) {
      errors.push(`${label} prepMinutes must be an integer between 1 and 90 (got ${r.prepMinutes})`);
    }
    if (!Number.isInteger(r.servings) || r.servings < 1 || r.servings > 12) {
      errors.push(`${label} servings must be an integer between 1 and 12 (got ${r.servings})`);
    }

    // ingredients
    if (!Array.isArray(r.ingredients) || r.ingredients.length < 2) {
      errors.push(`${label} ingredients must be an array with at least 2 items`);
    } else {
      r.ingredients.forEach((ing, iIdx) => {
        const iLabel = `${label} ingredient[${iIdx}]`;
        if (!ing || typeof ing !== 'object') {
          errors.push(`${iLabel} must be an object`);
          return;
        }
        if (typeof ing.name !== 'string' || ing.name.trim().length === 0) {
          errors.push(`${iLabel} missing name`);
        }
        if (typeof ing.quantity !== 'number' || !Number.isFinite(ing.quantity) || ing.quantity <= 0) {
          errors.push(`${iLabel} (${ing.name}) quantity must be a positive number (got ${ing.quantity})`);
        }
        if (typeof ing.unit !== 'string' || !ALLOWED_UNITS.has(ing.unit)) {
          errors.push(`${iLabel} (${ing.name}) invalid unit "${ing.unit}"`);
        }
        if (typeof ing.notes !== 'string') {
          errors.push(`${iLabel} (${ing.name}) notes must be a string`);
        }
        if (typeof ing.category !== 'string' || !ALLOWED_CATEGORIES.has(ing.category)) {
          errors.push(`${iLabel} (${ing.name}) invalid category "${ing.category}"`);
        } else if (typeof ing.name === 'string' && ing.name.trim().length > 0) {
          const key = ing.name.trim().toLowerCase();
          if (!ingredientCategories.has(key)) {
            ingredientCategories.set(key, { display: ing.name.trim(), categories: new Map() });
          }
          const entry = ingredientCategories.get(key);
          if (!entry.categories.has(ing.category)) {
            entry.categories.set(ing.category, []);
          }
          entry.categories.get(ing.category).push(r.slug);
        }
      });
    }

    // steps
    if (!Array.isArray(r.steps) || r.steps.length < 2) {
      errors.push(`${label} steps must be an array with at least 2 steps`);
    } else {
      r.steps.forEach((s, sIdx) => {
        if (typeof s !== 'string' || s.trim().length < 10) {
          errors.push(`${label} step[${sIdx}] must be a descriptive string`);
        }
      });
    }

    // nutrition
    const n = r.nutrition;
    if (!n || typeof n !== 'object') {
      errors.push(`${label} missing nutrition object`);
    } else {
      const numFields = ['calories', 'proteinG', 'carbsG', 'fatG', 'fiberG', 'sugarG'];
      for (const field of numFields) {
        if (typeof n[field] !== 'number' || !Number.isFinite(n[field]) || n[field] < 0) {
          errors.push(`${label} nutrition.${field} must be a non-negative number (got ${n[field]})`);
        }
      }
      if (n.isEstimate !== true) {
        errors.push(`${label} nutrition.isEstimate must be true to label nutrition as an estimate`);
      }
      if (n.calories < 10 || n.calories > 900) {
        errors.push(`${label} nutrition.calories out of plausible range: ${n.calories}`);
      }
      if (n.sugarG > n.carbsG + 1) {
        errors.push(`${label} nutrition.sugarG (${n.sugarG}) exceeds carbsG (${n.carbsG})`);
      }
      if (n.fiberG > n.carbsG + 1) {
        errors.push(`${label} nutrition.fiberG (${n.fiberG}) exceeds carbsG (${n.carbsG})`);
      }

      const minExpected = n.proteinG * 4 + Math.max(0, n.carbsG - n.fiberG) * 4 + n.fatG * 9;
      const maxExpected = n.proteinG * 4 + n.carbsG * 4 + n.fatG * 9;
      const tolerance = Math.max(35, n.calories * 0.25);
      if (n.calories < minExpected - tolerance || n.calories > maxExpected + tolerance) {
        errors.push(
          `${label} nutrition calories (${n.calories}) inconsistent with macros (expected roughly ${Math.round(minExpected)}-${Math.round(maxExpected)} kcal)`
        );
      }

      if (r.type === 'juice' && n.fatG > 3) {
        errors.push(`${label} juice has unusually high fatG (${n.fatG})`);
      }
    }

    // healthNote
    if (typeof r.healthNote !== 'string' || r.healthNote.trim().length < 20) {
      errors.push(`${label} healthNote must be at least 20 characters`);
    } else if (MEDICAL_CLAIM_REGEX.test(r.healthNote)) {
      const match = r.healthNote.match(MEDICAL_CLAIM_REGEX);
      errors.push(`${label} healthNote contains potential medical-claim wording ("${match[0]}")`);
    }

    // tags
    if (!Array.isArray(r.tags) || r.tags.length < 2) {
      errors.push(`${label} tags must have at least 2 entries`);
    } else {
      const tagSet = new Set();
      for (const t of r.tags) {
        if (typeof t !== 'string' || !ALLOWED_TAGS.has(t)) {
          errors.push(`${label} invalid tag "${t}"`);
        } else if (tagSet.has(t)) {
          errors.push(`${label} duplicate tag "${t}"`);
        } else {
          tagSet.add(t);
          tagCounts[t] = (tagCounts[t] || 0) + 1;
        }
      }

      if (n && typeof n === 'object') {
        for (const [tag, rule] of Object.entries(FITNESS_RULES)) {
          if (!tagSet.has(tag)) continue;
          if (rule.minCalories !== undefined && n.calories < rule.minCalories) {
            errors.push(`${label} tagged ${tag} needs at least ${rule.minCalories} kcal (got ${n.calories})`);
          }
          if (rule.maxCalories !== undefined && n.calories > rule.maxCalories) {
            errors.push(`${label} tagged ${tag} needs at most ${rule.maxCalories} kcal (got ${n.calories})`);
          }
          if (rule.minProteinG !== undefined && n.proteinG < rule.minProteinG) {
            errors.push(`${label} tagged ${tag} needs at least ${rule.minProteinG} g protein (got ${n.proteinG})`);
          }
          if (rule.minFiberG !== undefined && n.fiberG < rule.minFiberG) {
            errors.push(`${label} tagged ${tag} needs at least ${rule.minFiberG} g fiber (got ${n.fiberG})`);
          }
        }
        if (
          tagSet.has('recovery') &&
          n.proteinG < 15 &&
          !/protein/i.test(r.healthNote || '')
        ) {
          errors.push(`${label} low-protein recovery recipe must say so in its healthNote`);
        }
      }
    }

    // dietary
    if (!Array.isArray(r.dietary) || r.dietary.length < 1) {
      errors.push(`${label} dietary must have at least 1 entry`);
    } else {
      const dietSet = new Set();
      for (const d of r.dietary) {
        if (typeof d !== 'string' || !ALLOWED_DIETARY.has(d)) {
          errors.push(`${label} invalid dietary label "${d}"`);
        } else if (dietSet.has(d)) {
          errors.push(`${label} duplicate dietary label "${d}"`);
        } else {
          dietSet.add(d);
          dietaryCounts[d] = (dietaryCounts[d] || 0) + 1;
        }
      }

      const ingText = (r.ingredients || []).map((i) => `${i.name} ${i.notes}`).join(' | ');
      const hasAnimalDairy = (r.ingredients || []).some(
        (i) => DAIRY_REGEX.test(i.name) && !PLANT_DAIRY_EXCEPTIONS.test(i.name)
      );
      const hasHoney = (r.ingredients || []).some((i) => /\bhoney\b/i.test(i.name));
      const hasNuts = (r.ingredients || []).some((i) => NUT_REGEX.test(i.name));
      const hasSweetener = (r.ingredients || []).some((i) => i.category === 'sweetener');

      if (dietSet.has('vegan')) {
        if (!dietSet.has('dairy-free')) {
          errors.push(`${label} marked vegan must also include dairy-free`);
        }
        if (hasAnimalDairy || hasHoney) {
          errors.push(`${label} marked vegan contains animal ingredient (${ingText})`);
        }
      }
      if (dietSet.has('dairy-free') && hasAnimalDairy) {
        errors.push(`${label} marked dairy-free contains dairy ingredient (${ingText})`);
      }
      if (dietSet.has('nut-free') && hasNuts) {
        errors.push(`${label} marked nut-free contains nut ingredient (${ingText})`);
      }
      if (dietSet.has('low-sugar') && r.nutrition && r.nutrition.sugarG > 10) {
        errors.push(`${label} marked low-sugar has sugarG=${r.nutrition.sugarG} (> 10 g)`);
      }
      if (dietSet.has('high-protein') && r.nutrition && r.nutrition.proteinG < 15) {
        errors.push(`${label} marked high-protein has proteinG=${r.nutrition.proteinG} (< 15 g)`);
      }
      if (dietSet.has('no-added-sugar') && hasSweetener) {
        errors.push(`${label} marked no-added-sugar contains a sweetener ingredient`);
      }
    }

    // sources
    if (!Array.isArray(r.sources) || r.sources.length < 1) {
      errors.push(`${label} sources must be a non-empty array`);
    } else {
      for (const s of r.sources) {
        if (typeof s !== 'string' || !s.startsWith('https://')) {
          errors.push(`${label} source must be an https:// URL (got ${s})`);
        } else {
          try {
            new URL(s);
          } catch {
            errors.push(`${label} malformed source URL: ${s}`);
          }
        }
      }
    }
  });

  for (const { display, categories } of ingredientCategories.values()) {
    if (categories.size > 1) {
      const detail = [...categories.entries()]
        .map(([category, slugs]) => `${category} (${slugs.join(', ')})`)
        .join('; ');
      errors.push(`Ingredient "${display}" uses different categories across recipes: ${detail}`);
    }
  }

  // Verify existing 12 frontend slugs are all reused
  if (fs.existsSync(EXISTING_FRONTEND_PATH)) {
    const tsContent = fs.readFileSync(EXISTING_FRONTEND_PATH, 'utf8');
    const existingSlugs = [...tsContent.matchAll(/slug:\s*'([^']+)'/g)].map((m) => m[1]);
    for (const s of existingSlugs) {
      if (!seenSlugs.has(s)) {
        errors.push(`Existing frontend recipe slug "${s}" is missing from data/recipes.json`);
      }
    }
  }

  if (errors.length > 0) {
    fail(errors);
  }

  console.log('Validation PASSED!');
  console.log(`Total recipes: ${recipes.length}`);
  console.log('Counts by type:', JSON.stringify(typeCounts));
  console.log(
    'Counts by tag:',
    JSON.stringify(
      Object.fromEntries(Object.entries(tagCounts).sort((a, b) => b[1] - a[1]))
    )
  );
  console.log(
    'Counts by dietary:',
    JSON.stringify(
      Object.fromEntries(Object.entries(dietaryCounts).sort((a, b) => b[1] - a[1]))
    )
  );
}

main();
