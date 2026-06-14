package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.NutritionGoal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface INutritionGoalDao extends IAbstractDao<NutritionGoal, UUID> {
    Optional<NutritionGoal> findFirstByOwnerAndActiveToIsNullOrderByActiveFromDesc(AppUser owner);

    List<NutritionGoal> findByOwnerOrderByActiveFromDesc(AppUser owner);

    void deleteByOwner(AppUser owner);
}
