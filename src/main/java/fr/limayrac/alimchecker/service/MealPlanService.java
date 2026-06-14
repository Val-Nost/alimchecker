package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.MealPlan;
import fr.limayrac.alimchecker.domain.PreparedMeal;
import fr.limayrac.alimchecker.domain.Recipe;
import fr.limayrac.alimchecker.repository.MealPlanRepository;
import fr.limayrac.alimchecker.repository.PreparedMealRepository;
import fr.limayrac.alimchecker.repository.RecipeRepository;
import fr.limayrac.alimchecker.web.dto.MealPlanDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MealPlanService {
    private final MealPlanRepository mealPlans;
    private final RecipeRepository recipes;
    private final PreparedMealRepository preparedMeals;

    @Transactional(readOnly = true)
    public List<MealPlanDtos.MealPlanResponse> list(AppUser owner, LocalDate start, LocalDate end) {
        return mealPlans.findByOwnerAndPlannedDateBetweenOrderByPlannedDateAsc(owner, start, end)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public MealPlanDtos.MealPlanResponse create(AppUser owner, MealPlanDtos.MealPlanRequest request) {
        MealPlan plan = new MealPlan();
        plan.setOwner(owner);
        apply(plan, owner, request);
        return toResponse(mealPlans.save(plan));
    }

    private void apply(MealPlan plan, AppUser owner, MealPlanDtos.MealPlanRequest request) {
        plan.setPlannedDate(request.plannedDate());
        plan.setMealType(request.mealType());
        plan.setPlannedPortions(request.plannedPortions());
        if (request.recipeId() != null) {
            Recipe recipe = recipes.findByIdAndOwner(request.recipeId(), owner)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
            plan.setRecipe(recipe);
        }
        if (request.preparedMealId() != null) {
            PreparedMeal preparedMeal = preparedMeals.findByIdAndOwner(request.preparedMealId(), owner)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prepared meal not found"));
            plan.setPreparedMeal(preparedMeal);
        }
    }

    private MealPlanDtos.MealPlanResponse toResponse(MealPlan plan) {
        return new MealPlanDtos.MealPlanResponse(
                plan.getId(),
                plan.getPlannedDate(),
                plan.getMealType(),
                plan.getRecipe() == null ? null : plan.getRecipe().getId(),
                plan.getRecipe() == null ? null : plan.getRecipe().getName(),
                plan.getPreparedMeal() == null ? null : plan.getPreparedMeal().getId(),
                plan.getPlannedPortions()
        );
    }
}
