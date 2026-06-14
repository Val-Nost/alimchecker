package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.NutritionGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NutritionGoalRepository extends JpaRepository<NutritionGoal, UUID> {
    Optional<NutritionGoal> findFirstByOwnerAndActiveToIsNullOrderByActiveFromDesc(AppUser owner);
    List<NutritionGoal> findByOwnerOrderByActiveFromDesc(AppUser owner);
    void deleteByOwner(AppUser owner);
}
