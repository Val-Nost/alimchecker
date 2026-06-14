package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipeRepository extends JpaRepository<Recipe, UUID> {
    List<Recipe> findByOwnerOrderByNameAsc(AppUser owner);

    Optional<Recipe> findByIdAndOwner(UUID id, AppUser owner);
    void deleteByOwner(AppUser owner);
}
