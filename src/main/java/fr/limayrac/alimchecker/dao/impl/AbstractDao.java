package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IAbstractDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Identifiable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaDelete;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

@Transactional
public abstract class AbstractDao<Business extends Identifiable<Id>, Id extends Serializable>
        implements IAbstractDao<Business, Id> {
    private static final Logger logger = LoggerFactory.getLogger(AbstractDao.class);

    @Getter
    private final Class<Business> businessClass;

    @PersistenceContext
    private EntityManager entityManager;

    protected AbstractDao(Class<Business> businessClass) {
        this.businessClass = businessClass;
    }

    protected EntityManager getEntityManager() {
        return entityManager;
    }

    protected CriteriaBuilder getBuilder() {
        return entityManager.getCriteriaBuilder();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Business> findById(Id id) {
        return Optional.ofNullable(entityManager.find(businessClass, id));
    }

    @Override
    public Business saveOrUpdate(Business entity) {
        try {
            if (entity.getId() == null) {
                entityManager.persist(entity);
                return entity;
            }
            return entityManager.merge(entity);
        } catch (RuntimeException ex) {
            logger.error("Unable to save entity {}: {}", businessClass.getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    @Override
    public boolean delete(Business entity) {
        try {
            Business managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
            entityManager.remove(managed);
            return true;
        } catch (RuntimeException ex) {
            logger.error("Unable to delete entity {}: {}", businessClass.getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Business> findAll() {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Business> criteria = builder.createQuery(businessClass);
        Root<Business> root = criteria.from(businessClass);
        criteria.select(root);
        return entityManager.createQuery(criteria).getResultList();
    }

    @Override
    public void saveOrUpdateAll(Iterable<Business> entities) {
        for (Business entity : entities) {
            saveOrUpdate(entity);
        }
    }

    @Override
    public boolean deleteAll(Iterable<Business> entities) {
        boolean status = true;
        for (Business entity : entities) {
            if (!delete(entity)) {
                status = false;
            }
        }
        return status;
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    protected Optional<Business> findSingle(CriteriaQuery<Business> criteria) {
        try {
            return Optional.of(entityManager.createQuery(criteria).getSingleResult());
        } catch (NoResultException ex) {
            return Optional.empty();
        }
    }

    protected TypedQuery<Business> createQuery(CriteriaQuery<Business> criteria) {
        return entityManager.createQuery(criteria);
    }

    protected List<Business> findByOwner(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Business> criteria = builder.createQuery(businessClass);
        Root<Business> root = criteria.from(businessClass);
        criteria.select(root).where(builder.equal(root.get("owner"), owner));
        return entityManager.createQuery(criteria).getResultList();
    }

    protected void deleteByOwner(AppUser owner) {
        findByOwner(owner).forEach(this::delete);
    }

    protected int bulkDeleteByOwner(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaDelete<Business> delete = builder.createCriteriaDelete(businessClass);
        Root<Business> root = delete.from(businessClass);
        delete.where(builder.equal(root.get("owner"), owner));
        return entityManager.createQuery(delete).executeUpdate();
    }

}
