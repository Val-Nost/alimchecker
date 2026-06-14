package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Recipe;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IRecipeDao extends IAbstractDao<Recipe, UUID> {
    List<Recipe> findByOwnerOrderByNameAsc(AppUser owner);

    Optional<Recipe> findByIdAndOwner(UUID id, AppUser owner);

    void deleteByOwner(AppUser owner);
}
