package com.smoothiegin.repository;

import com.smoothiegin.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findBySlug(String slug);

    /** Every tag with the number of recipes carrying it (zero included). */
    @Query(nativeQuery = true, value = """
            SELECT t.slug AS slug, t.label AS label, t.kind AS kind, COUNT(rt.recipe_id) AS recipeCount
            FROM tags t LEFT JOIN recipe_tags rt ON rt.tag_id = t.id
            GROUP BY t.id, t.slug, t.label, t.kind, t.sort_order
            ORDER BY t.kind, t.sort_order, t.label
            """)
    List<TagUsageRow> findUsage();

    interface TagUsageRow {
        String getSlug();

        String getLabel();

        String getKind();

        long getRecipeCount();
    }
}
