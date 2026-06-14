package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.NutritionGoal;
import fr.limayrac.alimchecker.domain.enums.ActivityLevel;
import fr.limayrac.alimchecker.domain.enums.GoalMode;
import fr.limayrac.alimchecker.domain.enums.GoalType;
import fr.limayrac.alimchecker.domain.enums.Sex;
import fr.limayrac.alimchecker.repository.NutritionGoalRepository;
import fr.limayrac.alimchecker.web.dto.NutritionGoalDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NutritionGoalService {
    private final NutritionGoalRepository goals;

    public List<NutritionGoalDtos.NutritionGoalResponse> history(AppUser owner) {
        return goals.findByOwnerOrderByActiveFromDesc(owner).stream().map(this::toResponse).toList();
    }

    @Transactional
    public NutritionGoalDtos.NutritionGoalResponse setGoal(AppUser owner, NutritionGoalDtos.NutritionGoalRequest request) {
        goals.findFirstByOwnerAndActiveToIsNullOrderByActiveFromDesc(owner)
                .ifPresent(current -> current.setActiveTo(LocalDate.now().minusDays(1)));
        NutritionGoal goal = new NutritionGoal();
        goal.setOwner(owner);
        goal.setMode(request.mode());
        goal.setGoalType(request.goalType());
        goal.setActiveFrom(LocalDate.now());
        if (request.mode() == GoalMode.AUTOMATIC) {
            applyAutomatic(owner, goal, request.goalType());
        } else {
            goal.setCalories(request.calories());
            goal.setProteinsG(request.proteinsG());
            goal.setCarbsG(request.carbsG());
            goal.setFatsG(request.fatsG());
        }
        return toResponse(goals.save(goal));
    }

    private void applyAutomatic(AppUser owner, NutritionGoal goal, GoalType goalType) {
        int age = owner.getDateOfBirth() == null ? 30 : Period.between(owner.getDateOfBirth(), LocalDate.now()).getYears();
        double weight = owner.getWeightKg() == null ? 75 : owner.getWeightKg().doubleValue();
        int height = owner.getHeightCm() == null ? 175 : owner.getHeightCm();
        double bmr = 10 * weight + 6.25 * height - 5 * age + (owner.getSex() == Sex.FEMALE ? -161 : 5);
        double calories = bmr * activityFactor(owner.getActivityLevel());
        if (goalType == GoalType.WEIGHT_LOSS) {
            calories -= 400;
        } else if (goalType == GoalType.MUSCLE_GAIN) {
            calories += 300;
        }
        int roundedCalories = (int) Math.round(calories);
        goal.setCalories(roundedCalories);
        goal.setProteinsG(BigDecimal.valueOf(weight * 1.8).setScale(0, RoundingMode.HALF_UP));
        goal.setFatsG(BigDecimal.valueOf((roundedCalories * 0.25) / 9).setScale(0, RoundingMode.HALF_UP));
        BigDecimal proteinCalories = goal.getProteinsG().multiply(BigDecimal.valueOf(4));
        BigDecimal fatCalories = goal.getFatsG().multiply(BigDecimal.valueOf(9));
        goal.setCarbsG(BigDecimal.valueOf(roundedCalories).subtract(proteinCalories).subtract(fatCalories)
                .divide(BigDecimal.valueOf(4), 0, RoundingMode.HALF_UP));
    }

    private double activityFactor(ActivityLevel level) {
        return switch (level == null ? ActivityLevel.MODERATE : level) {
            case SEDENTARY -> 1.2;
            case LIGHT -> 1.375;
            case MODERATE -> 1.55;
            case ACTIVE -> 1.725;
            case VERY_ACTIVE -> 1.9;
        };
    }

    private NutritionGoalDtos.NutritionGoalResponse toResponse(NutritionGoal goal) {
        return new NutritionGoalDtos.NutritionGoalResponse(
                goal.getId(),
                goal.getMode(),
                goal.getGoalType(),
                goal.getCalories(),
                goal.getProteinsG(),
                goal.getCarbsG(),
                goal.getFatsG(),
                goal.getActiveFrom(),
                goal.getActiveTo()
        );
    }
}
