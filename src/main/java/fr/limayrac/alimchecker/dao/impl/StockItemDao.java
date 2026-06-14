package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IStockItemDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.StockItem;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public class StockItemDao extends AbstractDao<StockItem, UUID> implements IStockItemDao {
    public StockItemDao() {
        super(StockItem.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockItem> findByOwnerOrderByExpirationDateAsc(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<StockItem> criteria = builder.createQuery(StockItem.class);
        Root<StockItem> root = criteria.from(StockItem.class);
        criteria.select(root)
                .where(builder.equal(root.get("owner"), owner))
                .orderBy(builder.asc(root.<LocalDate>get("expirationDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockItem> searchByOwnerAndProductName(AppUser owner, String name) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<StockItem> criteria = builder.createQuery(StockItem.class);
        Root<StockItem> root = criteria.from(StockItem.class);
        criteria.select(root)
                .where(
                        builder.equal(root.get("owner"), owner),
                        builder.like(builder.lower(root.get("product").get("name").as(String.class)), "%" + name.toLowerCase() + "%")
                )
                .orderBy(builder.asc(root.<LocalDate>get("expirationDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockItem> findByOwnerAndExpirationDateLessThanEqualOrderByExpirationDateAsc(AppUser owner, LocalDate date) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<StockItem> criteria = builder.createQuery(StockItem.class);
        Root<StockItem> root = criteria.from(StockItem.class);
        criteria.select(root)
                .where(
                        builder.equal(root.get("owner"), owner),
                        builder.lessThanOrEqualTo(root.<LocalDate>get("expirationDate"), date)
                )
                .orderBy(builder.asc(root.<LocalDate>get("expirationDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
