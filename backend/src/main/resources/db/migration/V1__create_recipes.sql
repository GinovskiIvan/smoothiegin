CREATE TABLE recipes (
    id          BIGSERIAL PRIMARY KEY,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    name        VARCHAR(200) NOT NULL,
    tagline     VARCHAR(300),
    calories    INTEGER NOT NULL,
    protein_g   INTEGER NOT NULL,
    ingredients JSONB NOT NULL DEFAULT '[]'::jsonb,
    steps       JSONB NOT NULL DEFAULT '[]'::jsonb
);

CREATE INDEX idx_recipes_slug ON recipes (slug);
