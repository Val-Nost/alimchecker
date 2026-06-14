package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IProductDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public class ProductDao extends AbstractDao<Product, UUID> implements IProductDao {
    public ProductDao() {
        super(Product.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByOwnerAndNameContainingIgnoreCase(AppUser owner, String name) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<Product> criteria = builder.createQuery(Product.class);
        Root<Product> root = criteria.from(Product.class);
        criteria.select(root)
                .where(
                        builder.equal(root.get("owner"), owner),
                        builder.like(builder.lower(root.get("name").as(String.class)), "%" + name.toLowerCase() + "%")
                )
                .orderBy(builder.asc(root.get("name")));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
