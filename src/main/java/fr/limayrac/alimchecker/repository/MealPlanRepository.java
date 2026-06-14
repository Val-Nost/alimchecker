package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MealPlanRepository extends JpaRepository<MealPlan, UUID> {
    List<MealPlan> findByOwnerAndPlannedDateBetweenOrderByPlannedDateAsc(AppUser owner, LocalDate start, LocalDate end);
    void deleteByOwner(AppUser owner);
}
