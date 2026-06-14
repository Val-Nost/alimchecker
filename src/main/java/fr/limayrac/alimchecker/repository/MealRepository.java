package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Meal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MealRepository extends JpaRepository<Meal, UUID> {
    List<Meal> findByOwnerAndMealDateBetweenOrderByMealDateAsc(AppUser owner, LocalDate start, LocalDate end);
    void deleteByOwner(AppUser owner);
}
