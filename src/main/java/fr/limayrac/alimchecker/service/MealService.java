package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.Meal;
import fr.limayrac.alimchecker.domain.MealItem;
import fr.limayrac.alimchecker.repository.PreparedMealRepository;
import fr.limayrac.alimchecker.repository.ProductRepository;
import fr.limayrac.alimchecker.repository.MealRepository;
import fr.limayrac.alimchecker.repository.RecipeRepository;
import fr.limayrac.alimchecker.web.dto.MealDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MealService {
    private final MealRepository meals;
    private final ProductRepository products;
    private final RecipeRepository recipes;
    private final PreparedMealRepository preparedMeals;

    @Transactional(readOnly = true)
    public List<MealDtos.MealResponse> list(AppUser owner, LocalDate start, LocalDate end) {
        return meals.findByOwnerAndMealDateBetweenOrderByMealDateAsc(owner, start, end).stream().map(this::toResponse).toList();
    }

    @Transactional
    public MealDtos.MealResponse create(AppUser owner, MealDtos.MealRequest request) {
        Meal meal = new Meal();
        meal.setOwner(owner);
        meal.setMealDate(request.mealDate());
        meal.setMealType(request.mealType());
        if (request.items() != null) {
            for (MealDtos.MealItemRequest itemRequest : request.items()) {
                MealItem item = new MealItem();
                item.setMeal(meal);
                if (itemRequest.productId() != null) {
                    item.setProduct(products.findById(itemRequest.productId())
                            .filter(product -> product.getOwner().getId().equals(owner.getId()))
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found")));
                }
                if (itemRequest.recipeId() != null) {
                    item.setRecipe(recipes.findByIdAndOwner(itemRequest.recipeId(), owner)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found")));
                }
                if (itemRequest.preparedMealId() != null) {
                    item.setPreparedMeal(preparedMeals.findByIdAndOwner(itemRequest.preparedMealId(), owner)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prepared meal not found")));
                }
                item.setQuantity(itemRequest.quantity());
                item.setCalories(itemRequest.calories());
                item.setProteinsG(itemRequest.proteinsG());
                item.setCarbsG(itemRequest.carbsG());
                item.setFatsG(itemRequest.fatsG());
                meal.getItems().add(item);
            }
        }
        recalculateTotals(meal);
        return toResponse(meals.save(meal));
    }

    @Transactional(readOnly = true)
    public List<MealDtos.NutritionCalendarDay> calendar(AppUser owner, LocalDate start, LocalDate end) {
        Map<LocalDate, List<Meal>> byDate = meals.findByOwnerAndMealDateBetweenOrderByMealDateAsc(owner, start, end)
                .stream().collect(Collectors.groupingBy(Meal::getMealDate));
        return start.datesUntil(end.plusDays(1))
                .map(date -> {
                    List<Meal> dayMeals = byDate.getOrDefault(date, List.of());
                    return new MealDtos.NutritionCalendarDay(
                            date,
                            dayMeals.stream().mapToInt(meal -> meal.getCalories() == null ? 0 : meal.getCalories()).sum(),
                            sum(dayMeals, Meal::getProteinsG),
                            sum(dayMeals, Meal::getCarbsG),
                            sum(dayMeals, Meal::getFatsG)
                    );
                })
                .toList();
    }

    private void recalculateTotals(Meal meal) {
        meal.setCalories(meal.getItems().stream().mapToInt(item -> item.getCalories() == null ? 0 : item.getCalories()).sum());
        meal.setProteinsG(sumItems(meal, MealItem::getProteinsG));
        meal.setCarbsG(sumItems(meal, MealItem::getCarbsG));
        meal.setFatsG(sumItems(meal, MealItem::getFatsG));
    }

    private MealDtos.MealResponse toResponse(Meal meal) {
        return new MealDtos.MealResponse(
                meal.getId(),
                meal.getMealDate(),
                meal.getMealType(),
                meal.getCalories(),
                meal.getProteinsG(),
                meal.getCarbsG(),
                meal.getFatsG()
        );
    }

    private BigDecimal sum(List<Meal> meals, java.util.function.Function<Meal, BigDecimal> getter) {
        return meals.stream().map(getter).filter(value -> value != null).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumItems(Meal meal, java.util.function.Function<MealItem, BigDecimal> getter) {
        return meal.getItems().stream().map(getter).filter(value -> value != null).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
