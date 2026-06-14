package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.MealType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class MealDtos {
    private MealDtos() {
    }

    public record MealItemRequest(
            UUID productId,
            UUID recipeId,
            UUID preparedMealId,
            BigDecimal quantity,
            Integer calories,
            BigDecimal proteinsG,
            BigDecimal carbsG,
            BigDecimal fatsG
    ) {
    }

    public record MealRequest(
            @NotNull LocalDate mealDate,
            @NotNull MealType mealType,
            List<MealItemRequest> items
    ) {
    }

    public record MealResponse(
            UUID id,
            LocalDate mealDate,
            MealType mealType,
            Integer calories,
            BigDecimal proteinsG,
            BigDecimal carbsG,
            BigDecimal fatsG
    ) {
    }

    public record NutritionCalendarDay(
            LocalDate date,
            Integer calories,
            BigDecimal proteinsG,
            BigDecimal carbsG,
            BigDecimal fatsG
    ) {
    }
}
