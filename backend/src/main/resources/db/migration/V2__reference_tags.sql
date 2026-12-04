-- Canonical dietary flags and health goals offered as filters. The importer maps
-- dataset values onto these slugs; values it does not recognise become new tags.

INSERT INTO tags (slug, label, kind, sort_order) VALUES
    ('vegan',        'Vegan',        'dietary', 10),
    ('dairy-free',   'Dairy-free',   'dietary', 20),
    ('gluten-free',  'Gluten-free',  'dietary', 30),
    ('nut-free',     'Nut-free',     'dietary', 40),
    ('low-sugar',    'Low sugar',    'dietary', 50),
    ('high-protein', 'High protein', 'dietary', 60);

INSERT INTO tags (slug, label, kind, sort_order) VALUES
    ('energy',            'Energy',            'health_goal', 10),
    ('immunity',          'Immunity',          'health_goal', 20),
    ('digestion',         'Digestion',         'health_goal', 30),
    ('skin',              'Skin',              'health_goal', 40),
    ('heart-health',      'Heart health',      'health_goal', 50),
    ('pre-workout',       'Pre-workout',       'health_goal', 60),
    ('post-workout',      'Post-workout',      'health_goal', 70),
    ('weight-management', 'Weight management', 'health_goal', 80),
    ('hydration',         'Hydration',         'health_goal', 90),
    ('anti-inflammatory', 'Anti-inflammatory', 'health_goal', 100),
    ('bone-health',       'Bone health',       'health_goal', 110),
    ('brain-health',      'Brain health',      'health_goal', 120),
    ('sleep',             'Sleep',             'health_goal', 130);
