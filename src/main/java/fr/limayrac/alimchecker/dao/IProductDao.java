package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Product;

import java.util.List;
import java.util.UUID;

public interface IProductDao extends IAbstractDao<Product, UUID> {
    List<Product> findByOwnerAndNameContainingIgnoreCase(AppUser owner, String name);

    void deleteByOwner(AppUser owner);
}
