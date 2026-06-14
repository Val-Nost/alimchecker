package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.Unit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class StockDtos {
    private StockDtos() {
    }

    public record StockItemRequest(
            @NotBlank String name,
            String category,
            @NotNull @PositiveOrZero BigDecimal quantity,
            @NotNull Unit unit,
            BigDecimal caloriesPer100g,
            BigDecimal proteinsPer100g,
            BigDecimal carbsPer100g,
            BigDecimal fatsPer100g,
            LocalDate purchaseDate,
            LocalDate expirationDate,
            String comment,
            boolean favorite,
            BigDecimal minimumThreshold,
            Integer preparedShelfLifeDays
    ) {
    }

    public record StockItemResponse(
            UUID id,
            UUID productId,
            String name,
            String category,
            BigDecimal quantity,
            Unit unit,
            BigDecimal caloriesPer100g,
            BigDecimal proteinsPer100g,
            BigDecimal carbsPer100g,
            BigDecimal fatsPer100g,
            LocalDate purchaseDate,
            LocalDate expirationDate,
            String expirationAlert,
            String comment,
            boolean favorite,
            BigDecimal minimumThreshold,
            Integer preparedShelfLifeDays
    ) {
    }
}
