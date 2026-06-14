package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IAppUserDao;
import fr.limayrac.alimchecker.domain.AppUser;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AppUserDao extends AbstractDao<AppUser, UUID> implements IAppUserDao {
    public AppUserDao() {
        super(AppUser.class);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AppUser> findByEmail(String email) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<AppUser> criteria = builder.createQuery(AppUser.class);
        Root<AppUser> root = criteria.from(AppUser.class);
        criteria.select(root).where(builder.equal(root.get("email"), email));
        return findSingle(criteria);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Long> criteria = builder.createQuery(Long.class);
        Root<AppUser> root = criteria.from(AppUser.class);
        criteria.select(builder.count(root)).where(builder.equal(root.get("email"), email));
        return getEntityManager().createQuery(criteria).getSingleResult() > 0;
    }
}
