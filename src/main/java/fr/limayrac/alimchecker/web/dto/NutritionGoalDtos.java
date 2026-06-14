package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.GoalMode;
import fr.limayrac.alimchecker.domain.enums.GoalType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class NutritionGoalDtos {
    private NutritionGoalDtos() {
    }

    public record NutritionGoalRequest(
            @NotNull GoalMode mode,
            @NotNull GoalType goalType,
            Integer calories,
            BigDecimal proteinsG,
            BigDecimal carbsG,
            BigDecimal fatsG
    ) {
    }

    public record NutritionGoalResponse(
            UUID id,
            GoalMode mode,
            GoalType goalType,
            Integer calories,
            BigDecimal proteinsG,
            BigDecimal carbsG,
            BigDecimal fatsG,
            LocalDate activeFrom,
            LocalDate activeTo
    ) {
    }
}
