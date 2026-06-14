package fr.limayrac.alimchecker.domain;

import fr.limayrac.alimchecker.domain.enums.Unit;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
public class WasteRecord implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private PreparedMeal preparedMeal;

    private LocalDate wasteDate;
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    private Unit unit;

    private BigDecimal estimatedCost;
    private String reason;
}
