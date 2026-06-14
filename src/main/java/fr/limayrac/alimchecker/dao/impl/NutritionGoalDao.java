package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.INutritionGoalDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.NutritionGoal;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.util.UUID;

@Repository
public class NutritionGoalDao extends AbstractDao<NutritionGoal, UUID> implements INutritionGoalDao {
    public NutritionGoalDao() {
        super(NutritionGoal.class);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NutritionGoal> findFirstByOwnerAndActiveToIsNullOrderByActiveFromDesc(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<NutritionGoal> criteria = builder.createQuery(NutritionGoal.class);
        Root<NutritionGoal> root = criteria.from(NutritionGoal.class);
        criteria.select(root)
                .where(
                        builder.equal(root.get("owner"), owner),
                        builder.isNull(root.get("activeTo"))
                )
                .orderBy(builder.desc(root.<LocalDate>get("activeFrom")));
        return createQuery(criteria).setMaxResults(1).getResultStream().findFirst();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NutritionGoal> findByOwnerOrderByActiveFromDesc(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<NutritionGoal> criteria = builder.createQuery(NutritionGoal.class);
        Root<NutritionGoal> root = criteria.from(NutritionGoal.class);
        criteria.select(root)
                .where(builder.equal(root.get("owner"), owner))
                .orderBy(builder.desc(root.<LocalDate>get("activeFrom")));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
