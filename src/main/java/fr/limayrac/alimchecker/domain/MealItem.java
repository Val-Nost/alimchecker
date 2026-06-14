package fr.limayrac.alimchecker.domain;

import fr.limayrac.alimchecker.domain.enums.Unit;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
public class MealItem implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Meal meal;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private Recipe recipe;

    @ManyToOne(fetch = FetchType.LAZY)
    private PreparedMeal preparedMeal;

    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    private Unit unit;

    private Integer calories;
    private BigDecimal proteinsG;
    private BigDecimal carbsG;
    private BigDecimal fatsG;
}
