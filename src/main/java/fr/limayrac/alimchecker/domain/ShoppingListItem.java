package fr.limayrac.alimchecker.domain;

import fr.limayrac.alimchecker.domain.enums.ShoppingItemStatus;
import fr.limayrac.alimchecker.domain.enums.Unit;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
public class ShoppingListItem implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ShoppingList shoppingList;

    private String name;
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    private Unit unit;

    @Enumerated(EnumType.STRING)
    private ShoppingItemStatus status = ShoppingItemStatus.TODO;
}
