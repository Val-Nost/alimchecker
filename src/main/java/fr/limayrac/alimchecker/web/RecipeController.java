package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.RecipeService;
import fr.limayrac.alimchecker.web.dto.PreparedMealDtos;
import fr.limayrac.alimchecker.web.dto.RecipeDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {
    private final CurrentUserService currentUserService;
    private final RecipeService recipeService;

    @GetMapping
    public List<RecipeDtos.RecipeResponse> list() {
        return recipeService.list(currentUserService.getCurrentUser());
    }

    @GetMapping("/{id}")
    public RecipeDtos.RecipeResponse get(@PathVariable UUID id) {
        return recipeService.get(currentUserService.getCurrentUser(), id);
    }

    @PostMapping
    public RecipeDtos.RecipeResponse create(@Valid @RequestBody RecipeDtos.RecipeRequest request) {
        return recipeService.create(currentUserService.getCurrentUser(), request);
    }

    @PutMapping("/{id}")
    public RecipeDtos.RecipeResponse update(@PathVariable UUID id, @Valid @RequestBody RecipeDtos.RecipeRequest request) {
        return recipeService.update(currentUserService.getCurrentUser(), id, request);
    }

    @PostMapping("/{id}/duplicate")
    public RecipeDtos.RecipeResponse duplicate(@PathVariable UUID id) {
        return recipeService.duplicate(currentUserService.getCurrentUser(), id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        recipeService.delete(currentUserService.getCurrentUser(), id);
    }

    @GetMapping("/suggestions/from-stock")
    public List<RecipeDtos.RecipeSuggestion> suggestFromStock() {
        return recipeService.suggestFromStock(currentUserService.getCurrentUser());
    }

    @GetMapping("/suggestions/by-ingredient/{productId}")
    public List<RecipeDtos.RecipeSuggestion> suggestByIngredient(@PathVariable UUID productId) {
        return recipeService.suggestByIngredient(currentUserService.getCurrentUser(), productId);
    }

    @PostMapping("/{id}/execute")
    public PreparedMealDtos.PreparedMealResponse execute(@PathVariable UUID id, @Valid @RequestBody RecipeDtos.ExecuteRecipeRequest request) {
        return recipeService.execute(currentUserService.getCurrentUser(), id, request);
    }
}
