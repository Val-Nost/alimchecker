package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.repository.*;
import fr.limayrac.alimchecker.security.JwtService;
import fr.limayrac.alimchecker.web.dto.AuthDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository users;
    private final MealPlanRepository mealPlans;
    private final MealRepository meals;
    private final WasteRecordRepository wasteRecords;
    private final ShoppingListRepository shoppingLists;
    private final PreparedMealRepository preparedMeals;
    private final RecipeRepository recipes;
    private final StockItemRepository stockItems;
    private final NutritionGoalRepository nutritionGoals;
    private final ProductRepository products;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        }
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        users.save(user);
        return new AuthDtos.AuthResponse(jwtService.createToken(user), toResponse(user));
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        AppUser user = users.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return new AuthDtos.AuthResponse(jwtService.createToken(user), toResponse(user));
    }

    @Transactional
    public AuthDtos.UserResponse updateProfile(AppUser user, AuthDtos.UpdateProfileRequest request) {
        if (request.username() != null && !request.username().isBlank()) {
            user.setUsername(request.username().trim());
        }
        user.setDateOfBirth(request.dateOfBirth());
        user.setSex(request.sex());
        user.setHeightCm(request.heightCm());
        user.setWeightKg(request.weightKg());
        user.setActivityLevel(request.activityLevel());
        user.setDietType(request.dietType());
        user.setAllergies(request.allergies());
        user.setIntolerances(request.intolerances());
        return toResponse(users.save(user));
    }

    public AuthDtos.UserResponse toResponse(AppUser user) {
        return new AuthDtos.UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getDateOfBirth(),
                user.getSex(),
                user.getHeightCm(),
                user.getWeightKg(),
                user.getActivityLevel(),
                user.getDietType(),
                user.getAllergies(),
                user.getIntolerances()
        );
    }

    @Transactional
    public void deleteAccount(AppUser user) {
        mealPlans.deleteByOwner(user);
        meals.deleteByOwner(user);
        wasteRecords.deleteByOwner(user);
        shoppingLists.deleteByOwner(user);
        preparedMeals.deleteByOwner(user);
        recipes.deleteByOwner(user);
        stockItems.deleteByOwner(user);
        nutritionGoals.deleteByOwner(user);
        products.deleteByOwner(user);
        users.delete(user);
    }
}
