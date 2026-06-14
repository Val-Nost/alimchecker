package fr.limayrac.alimchecker.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Recipe implements Identifiable<UUID> {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    private Integer portionsProduced;
    private Integer preparationMinutes;
    private Integer cookingMinutes;
    private String tags;
    private String photoUrl;

    @Column(length = 2000)
    private String comments;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position asc")
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "recipe_steps", joinColumns = @JoinColumn(name = "recipe_id"))
    @OrderColumn(name = "position")
    @Column(name = "instruction", length = 2000)
    private List<String> steps = new ArrayList<>();
}
