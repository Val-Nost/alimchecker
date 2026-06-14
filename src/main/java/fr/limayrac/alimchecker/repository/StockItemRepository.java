package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface StockItemRepository extends JpaRepository<StockItem, UUID> {
    List<StockItem> findByOwnerOrderByExpirationDateAsc(AppUser owner);
    @Query("""
            select item from StockItem item
            where item.owner = :owner
              and lower(item.product.name) like lower(concat('%', :name, '%'))
            order by item.expirationDate asc
            """)
    List<StockItem> searchByOwnerAndProductName(AppUser owner, String name);
    List<StockItem> findByOwnerAndExpirationDateLessThanEqualOrderByExpirationDateAsc(AppUser owner, LocalDate date);
    void deleteByOwner(AppUser owner);
}
