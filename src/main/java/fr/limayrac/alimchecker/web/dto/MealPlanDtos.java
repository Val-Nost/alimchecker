package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.MealType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public final class MealPlanDtos {
    private MealPlanDtos() {
    }

    public record MealPlanRequest(
            @NotNull LocalDate plannedDate,
            @NotNull MealType mealType,
            UUID recipeId,
            UUID preparedMealId,
            Integer plannedPortions
    ) {
    }

    public record MealPlanResponse(
            UUID id,
            LocalDate plannedDate,
            MealType mealType,
            UUID recipeId,
            String recipeName,
            UUID preparedMealId,
            Integer plannedPortions
    ) {
    }
}
