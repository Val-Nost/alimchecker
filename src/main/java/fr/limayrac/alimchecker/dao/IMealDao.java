package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Meal;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IMealDao extends IAbstractDao<Meal, UUID> {
    List<Meal> findByOwnerAndMealDateBetweenOrderByMealDateAsc(AppUser owner, LocalDate start, LocalDate end);

    void deleteByOwner(AppUser owner);
}
