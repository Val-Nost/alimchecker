package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.StockService;
import fr.limayrac.alimchecker.web.dto.StockDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {
    private final CurrentUserService currentUserService;
    private final StockService stockService;

    @GetMapping
    public List<StockDtos.StockItemResponse> list(@RequestParam(required = false) String search) {
        return stockService.list(currentUserService.getCurrentUser(), search);
    }

    @GetMapping("/expiring")
    public List<StockDtos.StockItemResponse> expiring(@RequestParam(defaultValue = "7") int days) {
        return stockService.expiring(currentUserService.getCurrentUser(), days);
    }

    @PostMapping
    public StockDtos.StockItemResponse create(@Valid @RequestBody StockDtos.StockItemRequest request) {
        return stockService.create(currentUserService.getCurrentUser(), request);
    }

    @PutMapping("/{id}")
    public StockDtos.StockItemResponse update(@PathVariable UUID id, @Valid @RequestBody StockDtos.StockItemRequest request) {
        return stockService.update(currentUserService.getCurrentUser(), id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        stockService.delete(currentUserService.getCurrentUser(), id);
    }
}
