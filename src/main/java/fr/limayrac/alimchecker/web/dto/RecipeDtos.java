package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.PreparedMealLocation;
import fr.limayrac.alimchecker.domain.enums.Unit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class RecipeDtos {
    private RecipeDtos() {
    }

    public record RecipeIngredientRequest(@NotNull UUID productId, @NotNull BigDecimal quantity, @NotNull Unit unit) {
    }

    public record RecipeRequest(
            @NotBlank String name,
            String description,
            @Positive Integer portionsProduced,
            Integer preparationMinutes,
            Integer cookingMinutes,
            List<RecipeIngredientRequest> ingredients,
            List<String> steps,
            String tags,
            String comments,
            String photoUrl
    ) {
    }

    public record RecipeIngredientResponse(UUID productId, String name, BigDecimal quantity, Unit unit) {
    }

    public record RecipeResponse(
            UUID id,
            String name,
            String description,
            Integer portionsProduced,
            Integer preparationMinutes,
            Integer cookingMinutes,
            List<RecipeIngredientResponse> ingredients,
            List<String> steps,
            String tags,
            String comments,
            String photoUrl
    ) {
    }

    public record RecipeSuggestion(UUID recipeId, String name, int missingIngredients, boolean immediatelyFeasible, boolean usesExpiringProduct) {
    }

    public record ExecuteRecipeRequest(
            @Positive Integer portionsPrepared,
            PreparedMealLocation location,
            LocalDate preparedDate
    ) {
    }
}
