package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IMealDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Meal;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public class MealDao extends AbstractDao<Meal, UUID> implements IMealDao {
    public MealDao() {
        super(Meal.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Meal> findByOwnerAndMealDateBetweenOrderByMealDateAsc(AppUser owner, LocalDate start, LocalDate end) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Meal> criteria = builder.createQuery(Meal.class);
        Root<Meal> root = criteria.from(Meal.class);
        criteria.select(root)
                .where(
                        builder.equal(root.get("owner"), owner),
                        builder.between(root.<LocalDate>get("mealDate"), start, end)
                )
                .orderBy(builder.asc(root.<LocalDate>get("mealDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
