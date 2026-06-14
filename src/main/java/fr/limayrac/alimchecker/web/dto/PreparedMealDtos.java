package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.PreparedMealLocation;

import java.time.LocalDate;
import java.util.UUID;

public final class PreparedMealDtos {
    private PreparedMealDtos() {
    }

    public record PreparedMealResponse(
            UUID id,
            UUID recipeId,
            String recipeName,
            LocalDate preparedDate,
            Integer initialPortions,
            Integer remainingPortions,
            LocalDate consumeByDate,
            PreparedMealLocation location
    ) {
    }
}
