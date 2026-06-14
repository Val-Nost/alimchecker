package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.ShoppingList;

import java.util.List;
import java.util.UUID;

public interface IShoppingListDao extends IAbstractDao<ShoppingList, UUID> {
    List<ShoppingList> findByOwnerOrderByShoppingDateDesc(AppUser owner);

    void deleteByOwner(AppUser owner);
}
