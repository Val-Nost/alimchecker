package fr.limayrac.alimchecker.domain;

import fr.limayrac.alimchecker.domain.enums.GoalMode;
import fr.limayrac.alimchecker.domain.enums.GoalType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
public class NutritionGoal implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalType goalType;

    private Integer calories;
    private BigDecimal proteinsG;
    private BigDecimal carbsG;
    private BigDecimal fatsG;
    private LocalDate activeFrom;
    private LocalDate activeTo;
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
