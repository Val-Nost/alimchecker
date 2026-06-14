package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.MealPlan;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IMealPlanDao extends IAbstractDao<MealPlan, UUID> {
    List<MealPlan> findByOwnerAndPlannedDateBetweenOrderByPlannedDateAsc(AppUser owner, LocalDate start, LocalDate end);

    void deleteByOwner(AppUser owner);
}
