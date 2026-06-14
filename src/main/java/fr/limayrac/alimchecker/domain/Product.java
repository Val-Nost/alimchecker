package fr.limayrac.alimchecker.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Product implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;

    @Column(nullable = false)
    private String name;

    private String category;
    private String brand;
    private BigDecimal caloriesPer100g;
    private BigDecimal proteinsPer100g;
    private BigDecimal carbsPer100g;
    private BigDecimal fatsPer100g;
    private Integer preparedShelfLifeDays;
}
