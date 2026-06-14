package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Product;
import fr.limayrac.alimchecker.domain.StockItem;
import fr.limayrac.alimchecker.repository.StockItemRepository;
import fr.limayrac.alimchecker.web.dto.StockDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockService {
    private final StockItemRepository stockItems;

    public List<StockDtos.StockItemResponse> list(AppUser owner, String search) {
        List<StockItem> items = search == null || search.isBlank()
                ? stockItems.findByOwnerOrderByExpirationDateAsc(owner)
                : stockItems.searchByOwnerAndProductName(owner, search);
        return items.stream().map(this::toResponse).toList();
    }

    public List<StockDtos.StockItemResponse> expiring(AppUser owner, int days) {
        return stockItems.findByOwnerAndExpirationDateLessThanEqualOrderByExpirationDateAsc(owner, LocalDate.now().plusDays(days))
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public StockDtos.StockItemResponse create(AppUser owner, StockDtos.StockItemRequest request) {
        Product product = new Product();
        applyProduct(product, owner, request);
        StockItem item = new StockItem();
        item.setOwner(owner);
        item.setProduct(product);
        applyStock(item, request);
        return toResponse(stockItems.save(item));
    }

    @Transactional
    public StockDtos.StockItemResponse update(AppUser owner, UUID id, StockDtos.StockItemRequest request) {
        StockItem item = getOwned(owner, id);
        applyProduct(item.getProduct(), owner, request);
        applyStock(item, request);
        return toResponse(item);
    }

    @Transactional
    public void delete(AppUser owner, UUID id) {
        stockItems.delete(getOwned(owner, id));
    }

    public StockItem getOwned(AppUser owner, UUID id) {
        return stockItems.findById(id)
                .filter(item -> item.getOwner().getId().equals(owner.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock item not found"));
    }

    public StockDtos.StockItemResponse toResponse(StockItem item) {
        Product product = item.getProduct();
        return new StockDtos.StockItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getCategory(),
                item.getQuantity(),
                item.getUnit(),
                product.getCaloriesPer100g(),
                product.getProteinsPer100g(),
                product.getCarbsPer100g(),
                product.getFatsPer100g(),
                item.getPurchaseDate(),
                item.getExpirationDate(),
                expirationAlert(item.getExpirationDate()),
                item.getComment(),
                item.isFavorite(),
                item.getMinimumThreshold(),
                product.getPreparedShelfLifeDays()
        );
    }

    private void applyProduct(Product product, AppUser owner, StockDtos.StockItemRequest request) {
        product.setOwner(owner);
        product.setName(request.name().trim());
        product.setCategory(request.category());
        product.setCaloriesPer100g(request.caloriesPer100g());
        product.setProteinsPer100g(request.proteinsPer100g());
        product.setCarbsPer100g(request.carbsPer100g());
        product.setFatsPer100g(request.fatsPer100g());
        product.setPreparedShelfLifeDays(request.preparedShelfLifeDays());
    }

    private void applyStock(StockItem item, StockDtos.StockItemRequest request) {
        item.setQuantity(request.quantity());
        item.setUnit(request.unit());
        item.setPurchaseDate(request.purchaseDate());
        item.setExpirationDate(request.expirationDate());
        item.setComment(request.comment());
        item.setFavorite(request.favorite());
        item.setMinimumThreshold(request.minimumThreshold());
    }

    private String expirationAlert(LocalDate expirationDate) {
        if (expirationDate == null) {
            return null;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        if (days < 0) {
            return "EXPIRED";
        }
        if (days == 0) {
            return "EXPIRES_TODAY";
        }
        if (days <= 3) {
            return "EXPIRES_IN_3_DAYS";
        }
        if (days <= 7) {
            return "EXPIRES_IN_7_DAYS";
        }
        return null;
    }
}
