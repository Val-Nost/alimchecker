package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IMealPlanDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.MealPlan;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public class MealPlanDao extends AbstractDao<MealPlan, UUID> implements IMealPlanDao {
    public MealPlanDao() {
        super(MealPlan.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MealPlan> findByOwnerAndPlannedDateBetweenOrderByPlannedDateAsc(AppUser owner, LocalDate start, LocalDate end) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<MealPlan> criteria = builder.createQuery(MealPlan.class);
        Root<MealPlan> root = criteria.from(MealPlan.class);
        criteria.select(root)
                .where(
                        builder.equal(root.get("owner"), owner),
                        builder.between(root.<LocalDate>get("plannedDate"), start, end)
                )
                .orderBy(builder.asc(root.<LocalDate>get("plannedDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
