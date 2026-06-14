package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.PreparedMeal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IPreparedMealDao extends IAbstractDao<PreparedMeal, UUID> {
    List<PreparedMeal> findByOwnerOrderByConsumeByDateAsc(AppUser owner);

    Optional<PreparedMeal> findByIdAndOwner(UUID id, AppUser owner);

    void deleteByOwner(AppUser owner);
}
