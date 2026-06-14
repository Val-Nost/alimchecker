package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.NutritionGoalService;
import fr.limayrac.alimchecker.web.dto.NutritionGoalDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nutrition-goals")
@RequiredArgsConstructor
public class NutritionGoalController {
    private final CurrentUserService currentUserService;
    private final NutritionGoalService nutritionGoalService;

    @GetMapping
    public List<NutritionGoalDtos.NutritionGoalResponse> history() {
        return nutritionGoalService.history(currentUserService.getCurrentUser());
    }

    @PostMapping
    public NutritionGoalDtos.NutritionGoalResponse setGoal(@Valid @RequestBody NutritionGoalDtos.NutritionGoalRequest request) {
        return nutritionGoalService.setGoal(currentUserService.getCurrentUser(), request);
    }
}
