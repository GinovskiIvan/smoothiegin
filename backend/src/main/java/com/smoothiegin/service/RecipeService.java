package com.smoothiegin.service;

import com.smoothiegin.model.Recipe;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class RecipeService {

    private final List<Recipe> recipes = new ArrayList<>();

    @PostConstruct
    void seed() {
        recipes.add(new Recipe(
                1L,
                "iron-berry",
                "Iron Berry",
                "Post-lift recovery",
                420,
                32,
                List.of(
                        "1 cup frozen mixed berries",
                        "1 scoop whey protein (vanilla or unflavored)",
                        "1 banana",
                        "1 cup unsweetened almond milk",
                        "1 tbsp peanut butter",
                        "Handful of spinach"
                ),
                List.of(
                        "Add liquid to the blender first.",
                        "Add berries, banana, spinach, peanut butter, and protein.",
                        "Blend until smooth and thick — 45–60 seconds.",
                        "Drink within 30 minutes of training."
                )
        ));

        recipes.add(new Recipe(
                2L,
                "pre-war-green",
                "Pre-War Green",
                "Pre-workout fuel",
                310,
                18,
                List.of(
                        "1 green apple, cored",
                        "1/2 cucumber",
                        "1 cup spinach",
                        "1/2 scoop whey or plant protein",
                        "Juice of 1/2 lemon",
                        "1 tsp honey or maple",
                        "1 cup cold water + ice"
                ),
                List.of(
                        "Rough-chop apple and cucumber.",
                        "Blend all ingredients until bright green and pourable.",
                        "Sip 20–40 minutes before you hit the rack."
                )
        ));

        recipes.add(new Recipe(
                3L,
                "plate-carrier-protein",
                "Plate Carrier Protein",
                "High-protein mass builder",
                560,
                48,
                List.of(
                        "2 scoops whey protein (chocolate)",
                        "1 cup whole milk or oat milk",
                        "1 banana",
                        "2 tbsp peanut butter",
                        "1/2 cup rolled oats",
                        "1 tsp cocoa powder",
                        "Ice cubes"
                ),
                List.of(
                        "Blend oats briefly to break them down.",
                        "Add remaining ingredients and blend until creamy.",
                        "Use as a meal-replacement shake on heavy days."
                )
        ));

        recipes.add(new Recipe(
                4L,
                "deadlift-date",
                "Deadlift Date",
                "Carb-load for heavy pulls",
                480,
                28,
                List.of(
                        "4–5 Medjool dates, pitted",
                        "1 scoop whey protein",
                        "1 banana",
                        "1 tbsp almond butter",
                        "1 cup oat milk",
                        "Pinch of sea salt",
                        "Dash of cinnamon"
                ),
                List.of(
                        "Soak dates in warm water 5 minutes if firm, then drain.",
                        "Blend everything until smooth.",
                        "Best 60–90 minutes before a deadlift session."
                )
        ));

        recipes.add(new Recipe(
                5L,
                "rack-pull-mocha",
                "Rack-Pull Mocha",
                "Caffeine + protein for volume day",
                350,
                35,
                List.of(
                        "1 shot espresso or 1/2 cup strong coffee, cooled",
                        "1.5 scoops whey protein (chocolate or mocha)",
                        "1 cup unsweetened almond milk",
                        "1 frozen banana",
                        "1 tsp cocoa powder",
                        "Ice"
                ),
                List.of(
                        "Cool coffee fully so it does not melt the ice.",
                        "Blend until frothy.",
                        "Drink 30 minutes before accessory work."
                )
        ));

        recipes.add(new Recipe(
                6L,
                "barbell-berry-oat",
                "Barbell Berry Oat",
                "Breakfast before morning training",
                440,
                30,
                List.of(
                        "1/2 cup rolled oats",
                        "1 cup frozen strawberries",
                        "1 scoop whey protein",
                        "1 cup milk of choice",
                        "1 tbsp chia seeds",
                        "1 tsp honey (optional)"
                ),
                List.of(
                        "Blend oats and liquid first for a smoother texture.",
                        "Add remaining ingredients; blend 45 seconds.",
                        "Sit 2 minutes so chia thickens slightly, then go."
                )
        ));

        recipes.add(new Recipe(
                7L,
                "cut-day-citrus",
                "Cut-Day Citrus",
                "Lean cut, still hits protein",
                280,
                36,
                List.of(
                        "1 scoop whey isolate",
                        "1 orange, peeled",
                        "1/2 cup frozen mango",
                        "1 cup water or iced green tea",
                        "Juice of 1/2 lime",
                        "Ice"
                ),
                List.of(
                        "Blend until bright and icy.",
                        "Zero fluff — use on deficit days around training."
                )
        ));

        recipes.add(new Recipe(
                8L,
                "gym-bag-pb-banana",
                "Gym-Bag PB Banana",
                "Classic locker-room staple",
                390,
                34,
                List.of(
                        "1 banana",
                        "1.5 scoops whey protein",
                        "1.5 tbsp peanut butter",
                        "1 cup milk of choice",
                        "Dash of cinnamon",
                        "Ice"
                ),
                List.of(
                        "Toss everything in the blender.",
                        "Blend 30–40 seconds.",
                        "Pack in a shaker bottle if you train away from home — shake again before drinking."
                )
        ));
    }

    public List<Recipe> findAll() {
        return Collections.unmodifiableList(recipes);
    }

    public Optional<Recipe> findById(Long id) {
        return recipes.stream().filter(r -> r.getId().equals(id)).findFirst();
    }
}
