package fr.limayrac.alimchecker.domain;

import fr.limayrac.alimchecker.domain.enums.ActivityLevel;
import fr.limayrac.alimchecker.domain.enums.DietType;
import fr.limayrac.alimchecker.domain.enums.Sex;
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
@Table(name = "app_users")
public class AppUser implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String username;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Sex sex;

    private Integer heightCm;
    private BigDecimal weightKg;

    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel;

    @Enumerated(EnumType.STRING)
    private DietType dietType = DietType.OMNIVORE;

    @Column(length = 1000)
    private String allergies;

    @Column(length = 1000)
    private String intolerances;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
