INSERT INTO recipes (slug, name, tagline, calories, protein_g, ingredients, steps) VALUES
(
  'iron-berry',
  'Iron Berry',
  'Post-lift recovery',
  420,
  32,
  '["1 cup frozen mixed berries","1 scoop whey protein (vanilla or unflavored)","1 banana","1 cup unsweetened almond milk","1 tbsp peanut butter","Handful of spinach"]'::jsonb,
  '["Add liquid to the blender first.","Add berries, banana, spinach, peanut butter, and protein.","Blend until smooth and thick — 45–60 seconds.","Drink within 30 minutes of training."]'::jsonb
),
(
  'pre-war-green',
  'Pre-War Green',
  'Pre-workout fuel',
  310,
  18,
  '["1 green apple, cored","1/2 cucumber","1 cup spinach","1/2 scoop whey or plant protein","Juice of 1/2 lemon","1 tsp honey or maple","1 cup cold water + ice"]'::jsonb,
  '["Rough-chop apple and cucumber.","Blend all ingredients until bright green and pourable.","Sip 20–40 minutes before you hit the rack."]'::jsonb
),
(
  'plate-carrier-protein',
  'Plate Carrier Protein',
  'High-protein mass builder',
  560,
  48,
  '["2 scoops whey protein (chocolate)","1 cup whole milk or oat milk","1 banana","2 tbsp peanut butter","1/2 cup rolled oats","1 tsp cocoa powder","Ice cubes"]'::jsonb,
  '["Blend oats briefly to break them down.","Add remaining ingredients and blend until creamy.","Use as a meal-replacement shake on heavy days."]'::jsonb
),
(
  'deadlift-date',
  'Deadlift Date',
  'Carb-load for heavy pulls',
  480,
  28,
  '["4–5 Medjool dates, pitted","1 scoop whey protein","1 banana","1 tbsp almond butter","1 cup oat milk","Pinch of sea salt","Dash of cinnamon"]'::jsonb,
  '["Soak dates in warm water 5 minutes if firm, then drain.","Blend everything until smooth.","Best 60–90 minutes before a deadlift session."]'::jsonb
),
(
  'rack-pull-mocha',
  'Rack-Pull Mocha',
  'Caffeine + protein for volume day',
  350,
  35,
  '["1 shot espresso or 1/2 cup strong coffee, cooled","1.5 scoops whey protein (chocolate or mocha)","1 cup unsweetened almond milk","1 frozen banana","1 tsp cocoa powder","Ice"]'::jsonb,
  '["Cool coffee fully so it does not melt the ice.","Blend until frothy.","Drink 30 minutes before accessory work."]'::jsonb
),
(
  'barbell-berry-oat',
  'Barbell Berry Oat',
  'Breakfast before morning training',
  440,
  30,
  '["1/2 cup rolled oats","1 cup frozen strawberries","1 scoop whey protein","1 cup milk of choice","1 tbsp chia seeds","1 tsp honey (optional)"]'::jsonb,
  '["Blend oats and liquid first for a smoother texture.","Add remaining ingredients; blend 45 seconds.","Sit 2 minutes so chia thickens slightly, then go."]'::jsonb
),
(
  'cut-day-citrus',
  'Cut-Day Citrus',
  'Lean cut, still hits protein',
  280,
  36,
  '["1 scoop whey isolate","1 orange, peeled","1/2 cup frozen mango","1 cup water or iced green tea","Juice of 1/2 lime","Ice"]'::jsonb,
  '["Blend until bright and icy.","Zero fluff — use on deficit days around training."]'::jsonb
),
(
  'gym-bag-pb-banana',
  'Gym-Bag PB Banana',
  'Classic locker-room staple',
  390,
  34,
  '["1 banana","1.5 scoops whey protein","1.5 tbsp peanut butter","1 cup milk of choice","Dash of cinnamon","Ice"]'::jsonb,
  '["Toss everything in the blender.","Blend 30–40 seconds.","Pack in a shaker bottle if you train away from home — shake again before drinking."]'::jsonb
);
