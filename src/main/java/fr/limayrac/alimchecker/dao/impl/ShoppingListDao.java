package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IShoppingListDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.ShoppingList;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public class ShoppingListDao extends AbstractDao<ShoppingList, UUID> implements IShoppingListDao {
    public ShoppingListDao() {
        super(ShoppingList.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShoppingList> findByOwnerOrderByShoppingDateDesc(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<ShoppingList> criteria = builder.createQuery(ShoppingList.class);
        Root<ShoppingList> root = criteria.from(ShoppingList.class);
        criteria.select(root)
                .where(builder.equal(root.get("owner"), owner))
                .orderBy(builder.desc(root.get("shoppingDate")));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
