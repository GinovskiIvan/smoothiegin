package com.smoothiegin.controller;

import com.smoothiegin.dto.IngredientOptionDto;
import com.smoothiegin.dto.TagOptionDto;
import com.smoothiegin.model.TagKind;
import com.smoothiegin.service.RecipeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Values the recipe filters can take, with how many recipes use each. */
@RestController
@RequestMapping("/api")
public class FilterOptionsController {

    private final RecipeService recipeService;

    public FilterOptionsController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/tags")
    public List<TagOptionDto> tags(@RequestParam(required = false) String kind) {
        TagKind tagKind = kind == null || kind.isBlank() ? null : TagKind.fromCode(kind)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "kind must be one of: health_goal, dietary, general"));
        return recipeService.tags(tagKind);
    }

    @GetMapping("/ingredients")
    public List<IngredientOptionDto> ingredients() {
        return recipeService.ingredients();
    }
}
