-- Fitness goal tags for the protein-focused recipe expansion.
-- Appended after V2's health_goal rows (sort_order 10-100); the importer maps dataset tags to these slugs.

INSERT INTO tags (slug, label, kind, sort_order) VALUES
    ('muscle-gain',      'Muscle gain',      'health_goal', 110),
    ('recovery',         'Recovery',         'health_goal', 120),
    ('meal-replacement', 'Meal replacement', 'health_goal', 130),
    ('cutting',          'Cutting',          'health_goal', 140);
