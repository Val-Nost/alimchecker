package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.PreparedMeal;
import fr.limayrac.alimchecker.domain.WasteRecord;
import fr.limayrac.alimchecker.repository.PreparedMealRepository;
import fr.limayrac.alimchecker.repository.WasteRecordRepository;
import fr.limayrac.alimchecker.web.dto.PreparedMealDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PreparedMealService {
    private final PreparedMealRepository preparedMeals;
    private final WasteRecordRepository wasteRecords;
    private final RecipeService recipeService;

    @Transactional(readOnly = true)
    public List<PreparedMealDtos.PreparedMealResponse> list(AppUser owner) {
        return preparedMeals.findByOwnerOrderByConsumeByDateAsc(owner).stream()
                .map(recipeService::toPreparedMealResponse)
                .toList();
    }

    @Transactional
    public PreparedMealDtos.PreparedMealResponse consumePortion(AppUser owner, UUID id) {
        PreparedMeal meal = getOwned(owner, id);
        decrement(meal);
        return recipeService.toPreparedMealResponse(meal);
    }

    @Transactional
    public PreparedMealDtos.PreparedMealResponse wastePortion(AppUser owner, UUID id, String reason) {
        PreparedMeal meal = getOwned(owner, id);
        decrement(meal);
        WasteRecord waste = new WasteRecord();
        waste.setOwner(owner);
        waste.setPreparedMeal(meal);
        waste.setWasteDate(LocalDate.now());
        waste.setQuantity(BigDecimal.ONE);
        waste.setReason(reason);
        wasteRecords.save(waste);
        return recipeService.toPreparedMealResponse(meal);
    }

    @Transactional
    public void delete(AppUser owner, UUID id) {
        preparedMeals.delete(getOwned(owner, id));
    }

    private PreparedMeal getOwned(AppUser owner, UUID id) {
        return preparedMeals.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prepared meal not found"));
    }

    private void decrement(PreparedMeal meal) {
        if (meal.getRemainingPortions() == null || meal.getRemainingPortions() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No remaining portion");
        }
        meal.setRemainingPortions(meal.getRemainingPortions() - 1);
    }
}
