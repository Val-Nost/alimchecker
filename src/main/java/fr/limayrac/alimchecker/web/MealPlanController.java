package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.MealPlanService;
import fr.limayrac.alimchecker.web.dto.MealPlanDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meal-plans")
@RequiredArgsConstructor
public class MealPlanController {
    private final CurrentUserService currentUserService;
    private final MealPlanService mealPlanService;

    @GetMapping
    public List<MealPlanDtos.MealPlanResponse> list(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return mealPlanService.list(currentUserService.getCurrentUser(), start, end);
    }

    @PostMapping
    public MealPlanDtos.MealPlanResponse create(@Valid @RequestBody MealPlanDtos.MealPlanRequest request) {
        return mealPlanService.create(currentUserService.getCurrentUser(), request);
    }
}
