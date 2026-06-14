package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.StockItem;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IStockItemDao extends IAbstractDao<StockItem, UUID> {
    List<StockItem> findByOwnerOrderByExpirationDateAsc(AppUser owner);

    List<StockItem> searchByOwnerAndProductName(AppUser owner, String name);

    List<StockItem> findByOwnerAndExpirationDateLessThanEqualOrderByExpirationDateAsc(AppUser owner, LocalDate date);

    void deleteByOwner(AppUser owner);
}
