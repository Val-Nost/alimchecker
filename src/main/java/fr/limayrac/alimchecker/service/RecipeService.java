package fr.limayrac.alimchecker.service;

import fr.limayrac.alimchecker.domain.*;
import fr.limayrac.alimchecker.domain.enums.PreparedMealLocation;
import fr.limayrac.alimchecker.repository.PreparedMealRepository;
import fr.limayrac.alimchecker.repository.ProductRepository;
import fr.limayrac.alimchecker.repository.RecipeRepository;
import fr.limayrac.alimchecker.repository.StockItemRepository;
import fr.limayrac.alimchecker.web.dto.PreparedMealDtos;
import fr.limayrac.alimchecker.web.dto.RecipeDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeService {
    private final RecipeRepository recipes;
    private final ProductRepository products;
    private final StockItemRepository stockItems;
    private final PreparedMealRepository preparedMeals;

    @Transactional(readOnly = true)
    public List<RecipeDtos.RecipeResponse> list(AppUser owner) {
        return recipes.findByOwnerOrderByNameAsc(owner).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RecipeDtos.RecipeResponse get(AppUser owner, UUID id) {
        return toResponse(getOwned(owner, id));
    }

    @Transactional
    public RecipeDtos.RecipeResponse create(AppUser owner, RecipeDtos.RecipeRequest request) {
        Recipe recipe = new Recipe();
        recipe.setOwner(owner);
        applyRecipe(recipe, owner, request);
        return toResponse(recipes.save(recipe));
    }

    @Transactional
    public RecipeDtos.RecipeResponse update(AppUser owner, UUID id, RecipeDtos.RecipeRequest request) {
        Recipe recipe = getOwned(owner, id);
        recipe.getIngredients().clear();
        recipe.getSteps().clear();
        applyRecipe(recipe, owner, request);
        return toResponse(recipe);
    }

    @Transactional
    public RecipeDtos.RecipeResponse duplicate(AppUser owner, UUID id) {
        Recipe source = getOwned(owner, id);
        Recipe copy = new Recipe();
        copy.setOwner(owner);
        copy.setName(source.getName() + " copie");
        copy.setDescription(source.getDescription());
        copy.setPortionsProduced(source.getPortionsProduced());
        copy.setPreparationMinutes(source.getPreparationMinutes());
        copy.setCookingMinutes(source.getCookingMinutes());
        copy.setTags(source.getTags());
        copy.setComments(source.getComments());
        copy.setPhotoUrl(source.getPhotoUrl());
        copy.getSteps().addAll(source.getSteps());
        for (RecipeIngredient ingredient : source.getIngredients()) {
            RecipeIngredient clone = new RecipeIngredient();
            clone.setRecipe(copy);
            clone.setProduct(ingredient.getProduct());
            clone.setQuantity(ingredient.getQuantity());
            clone.setUnit(ingredient.getUnit());
            clone.setPosition(ingredient.getPosition());
            copy.getIngredients().add(clone);
        }
        return toResponse(recipes.save(copy));
    }

    @Transactional
    public void delete(AppUser owner, UUID id) {
        recipes.delete(getOwned(owner, id));
    }

    @Transactional(readOnly = true)
    public List<RecipeDtos.RecipeSuggestion> suggestFromStock(AppUser owner) {
        List<StockItem> stock = stockItems.findByOwnerOrderByExpirationDateAsc(owner);
        Map<UUID, StockItem> stockByProduct = stock.stream()
                .collect(Collectors.toMap(item -> item.getProduct().getId(), Function.identity(), (left, right) -> left));
        return recipes.findByOwnerOrderByNameAsc(owner).stream()
                .map(recipe -> suggestion(recipe, stockByProduct))
                .sorted(Comparator.comparingInt(RecipeDtos.RecipeSuggestion::missingIngredients)
                        .thenComparing(RecipeDtos.RecipeSuggestion::usesExpiringProduct, Comparator.reverseOrder()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecipeDtos.RecipeSuggestion> suggestByIngredient(AppUser owner, UUID productId) {
        List<StockItem> stock = stockItems.findByOwnerOrderByExpirationDateAsc(owner);
        Map<UUID, StockItem> stockByProduct = stock.stream()
                .collect(Collectors.toMap(item -> item.getProduct().getId(), Function.identity(), (left, right) -> left));
        return recipes.findByOwnerOrderByNameAsc(owner).stream()
                .filter(recipe -> recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.getProduct().getId().equals(productId)))
                .map(recipe -> suggestion(recipe, stockByProduct))
                .sorted(Comparator.comparingInt(RecipeDtos.RecipeSuggestion::missingIngredients))
                .toList();
    }

    @Transactional
    public PreparedMealDtos.PreparedMealResponse execute(AppUser owner, UUID recipeId, RecipeDtos.ExecuteRecipeRequest request) {
        Recipe recipe = getOwned(owner, recipeId);
        List<StockItem> stock = stockItems.findByOwnerOrderByExpirationDateAsc(owner);
        Map<UUID, StockItem> stockByProduct = stock.stream()
                .collect(Collectors.toMap(item -> item.getProduct().getId(), Function.identity(), (left, right) -> left));
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            StockItem item = stockByProduct.get(ingredient.getProduct().getId());
            if (item == null || item.getQuantity().compareTo(ingredient.getQuantity()) < 0 || item.getUnit() != ingredient.getUnit()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient stock for " + ingredient.getProduct().getName());
            }
        }
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            StockItem item = stockByProduct.get(ingredient.getProduct().getId());
            item.setQuantity(item.getQuantity().subtract(ingredient.getQuantity()));
        }
        LocalDate preparedDate = request.preparedDate() == null ? LocalDate.now() : request.preparedDate();
        PreparedMeal meal = new PreparedMeal();
        meal.setOwner(owner);
        meal.setRecipe(recipe);
        meal.setPreparedDate(preparedDate);
        meal.setInitialPortions(request.portionsPrepared());
        meal.setRemainingPortions(request.portionsPrepared());
        meal.setLocation(request.location() == null ? PreparedMealLocation.FRIDGE : request.location());
        meal.setConsumeByDate(preparedDate.plusDays(shortestPreparedShelfLife(recipe)));
        return toPreparedMealResponse(preparedMeals.save(meal));
    }

    private Recipe getOwned(AppUser owner, UUID id) {
        return recipes.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
    }

    private void applyRecipe(Recipe recipe, AppUser owner, RecipeDtos.RecipeRequest request) {
        recipe.setName(request.name().trim());
        recipe.setDescription(request.description());
        recipe.setPortionsProduced(request.portionsProduced());
        recipe.setPreparationMinutes(request.preparationMinutes());
        recipe.setCookingMinutes(request.cookingMinutes());
        recipe.setTags(request.tags());
        recipe.setComments(request.comments());
        recipe.setPhotoUrl(request.photoUrl());
        if (request.steps() != null) {
            recipe.getSteps().addAll(request.steps());
        }
        if (request.ingredients() != null) {
            int position = 0;
            for (RecipeDtos.RecipeIngredientRequest ingredientRequest : request.ingredients()) {
                Product product = products.findById(ingredientRequest.productId())
                        .filter(candidate -> candidate.getOwner().getId().equals(owner.getId()))
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
                RecipeIngredient ingredient = new RecipeIngredient();
                ingredient.setRecipe(recipe);
                ingredient.setProduct(product);
                ingredient.setQuantity(ingredientRequest.quantity());
                ingredient.setUnit(ingredientRequest.unit());
                ingredient.setPosition(position++);
                recipe.getIngredients().add(ingredient);
            }
        }
    }

    private RecipeDtos.RecipeSuggestion suggestion(Recipe recipe, Map<UUID, StockItem> stockByProduct) {
        int missing = 0;
        boolean usesExpiring = false;
        for (RecipeIngredient ingredient : recipe.getIngredients()) {
            StockItem stockItem = stockByProduct.get(ingredient.getProduct().getId());
            if (stockItem == null || stockItem.getUnit() != ingredient.getUnit() || stockItem.getQuantity().compareTo(ingredient.getQuantity()) < 0) {
                missing++;
            } else if (stockItem.getExpirationDate() != null && !stockItem.getExpirationDate().isAfter(LocalDate.now().plusDays(7))) {
                usesExpiring = true;
            }
        }
        return new RecipeDtos.RecipeSuggestion(recipe.getId(), recipe.getName(), missing, missing == 0, usesExpiring);
    }

    private int shortestPreparedShelfLife(Recipe recipe) {
        return recipe.getIngredients().stream()
                .map(RecipeIngredient::getProduct)
                .map(Product::getPreparedShelfLifeDays)
                .filter(days -> days != null && days > 0)
                .min(Integer::compareTo)
                .orElse(3);
    }

    private RecipeDtos.RecipeResponse toResponse(Recipe recipe) {
        return new RecipeDtos.RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getDescription(),
                recipe.getPortionsProduced(),
                recipe.getPreparationMinutes(),
                recipe.getCookingMinutes(),
                recipe.getIngredients().stream()
                        .map(ingredient -> new RecipeDtos.RecipeIngredientResponse(
                                ingredient.getProduct().getId(),
                                ingredient.getProduct().getName(),
                                ingredient.getQuantity(),
                                ingredient.getUnit()))
                        .toList(),
                List.copyOf(recipe.getSteps()),
                recipe.getTags(),
                recipe.getComments(),
                recipe.getPhotoUrl()
        );
    }

    public PreparedMealDtos.PreparedMealResponse toPreparedMealResponse(PreparedMeal meal) {
        return new PreparedMealDtos.PreparedMealResponse(
                meal.getId(),
                meal.getRecipe().getId(),
                meal.getRecipe().getName(),
                meal.getPreparedDate(),
                meal.getInitialPortions(),
                meal.getRemainingPortions(),
                meal.getConsumeByDate(),
                meal.getLocation()
        );
    }
}
