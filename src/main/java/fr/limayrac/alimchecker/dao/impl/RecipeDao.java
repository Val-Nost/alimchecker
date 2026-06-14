package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IRecipeDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Recipe;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RecipeDao extends AbstractDao<Recipe, UUID> implements IRecipeDao {
    public RecipeDao() {
        super(Recipe.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Recipe> findByOwnerOrderByNameAsc(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Recipe> criteria = builder.createQuery(Recipe.class);
        Root<Recipe> root = criteria.from(Recipe.class);
        criteria.select(root)
                .distinct(true)
                .where(builder.equal(root.get("owner"), owner))
                .orderBy(builder.asc(root.get("name")));
        return createQuery(criteria).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Recipe> findByIdAndOwner(UUID id, AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Recipe> criteria = builder.createQuery(Recipe.class);
        Root<Recipe> root = criteria.from(Recipe.class);
        criteria.select(root).where(
                builder.equal(root.get("id"), id),
                builder.equal(root.get("owner"), owner)
        );
        return findSingle(criteria);
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
