package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IPreparedMealDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.PreparedMeal;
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
public class PreparedMealDao extends AbstractDao<PreparedMeal, UUID> implements IPreparedMealDao {
    public PreparedMealDao() {
        super(PreparedMeal.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PreparedMeal> findByOwnerOrderByConsumeByDateAsc(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<PreparedMeal> criteria = builder.createQuery(PreparedMeal.class);
        Root<PreparedMeal> root = criteria.from(PreparedMeal.class);
        criteria.select(root)
                .where(builder.equal(root.get("owner"), owner))
                .orderBy(builder.asc(root.<LocalDate>get("consumeByDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PreparedMeal> findByIdAndOwner(UUID id, AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<PreparedMeal> criteria = builder.createQuery(PreparedMeal.class);
        Root<PreparedMeal> root = criteria.from(PreparedMeal.class);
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
