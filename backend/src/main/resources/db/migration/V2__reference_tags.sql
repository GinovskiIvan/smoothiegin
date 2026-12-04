-- Controlled vocabularies from data/README.md. The importer maps dataset values onto
-- these slugs; a value it does not recognise is created as a new tag (with a warning).

INSERT INTO tags (slug, label, kind, sort_order) VALUES
    ('vegan',          'Vegan',          'dietary', 10),
    ('dairy-free',     'Dairy-free',     'dietary', 20),
    ('gluten-free',    'Gluten-free',    'dietary', 30),
    ('nut-free',       'Nut-free',       'dietary', 40),
    ('low-sugar',      'Low sugar',      'dietary', 50),
    ('no-added-sugar', 'No added sugar', 'dietary', 60),
    ('high-protein',   'High protein',   'dietary', 70);

INSERT INTO tags (slug, label, kind, sort_order) VALUES
    ('energy',            'Energy',            'health_goal', 10),
    ('immunity',          'Immunity',          'health_goal', 20),
    ('digestion',         'Digestion',         'health_goal', 30),
    ('skin',              'Skin',              'health_goal', 40),
    ('heart-health',      'Heart health',      'health_goal', 50),
    ('hydration',         'Hydration',         'health_goal', 60),
    ('anti-inflammatory', 'Anti-inflammatory', 'health_goal', 70),
    ('pre-workout',       'Pre-workout',       'health_goal', 80),
    ('post-workout',      'Post-workout',      'health_goal', 90),
    ('weight-management', 'Weight management', 'health_goal', 100);

INSERT INTO tags (slug, label, kind, sort_order) VALUES
    ('green',      'Green',      'general', 10),
    ('fruit',      'Fruity',     'general', 20),
    ('antioxidant','Antioxidant','general', 30),
    ('protein',    'Protein',    'general', 40),
    ('breakfast',  'Breakfast',  'general', 50),
    ('seasonal',   'Seasonal',   'general', 60);
