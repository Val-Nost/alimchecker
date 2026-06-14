package fr.limayrac.alimchecker.domain;

import fr.limayrac.alimchecker.domain.enums.PreparedMealLocation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
public class PreparedMeal implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Recipe recipe;

    private LocalDate preparedDate;
    private Integer initialPortions;
    private Integer remainingPortions;
    private LocalDate consumeByDate;

    @Enumerated(EnumType.STRING)
    private PreparedMealLocation location;
}
