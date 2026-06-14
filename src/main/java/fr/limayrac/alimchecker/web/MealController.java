package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.MealService;
import fr.limayrac.alimchecker.web.dto.MealDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
public class MealController {
    private final CurrentUserService currentUserService;
    private final MealService mealService;

    @GetMapping
    public List<MealDtos.MealResponse> list(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return mealService.list(currentUserService.getCurrentUser(), start, end);
    }

    @PostMapping
    public MealDtos.MealResponse create(@Valid @RequestBody MealDtos.MealRequest request) {
        return mealService.create(currentUserService.getCurrentUser(), request);
    }

    @GetMapping("/calendar")
    public List<MealDtos.NutritionCalendarDay> calendar(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return mealService.calendar(currentUserService.getCurrentUser(), start, end);
    }
}
