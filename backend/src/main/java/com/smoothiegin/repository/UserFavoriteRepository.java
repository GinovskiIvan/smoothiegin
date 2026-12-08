package com.smoothiegin.repository;

import com.smoothiegin.model.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, UserFavorite.Pk> {

    @Query("""
            select f from UserFavorite f
            join fetch f.recipe
            where f.userId = :userId
            order by f.createdAt desc
            """)
    List<UserFavorite> findByUserIdWithRecipe(@Param("userId") Long userId);

    Optional<UserFavorite> findByUserIdAndRecipeId(Long userId, Long recipeId);

    boolean existsByUserIdAndRecipeId(Long userId, Long recipeId);

    void deleteByUserIdAndRecipeId(Long userId, Long recipeId);

    @Query("select f.recipeId from UserFavorite f where f.userId = :userId")
    List<Long> findRecipeIdsByUserId(@Param("userId") Long userId);
}
