package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.PreparedMealService;
import fr.limayrac.alimchecker.web.dto.PreparedMealDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/prepared-meals")
@RequiredArgsConstructor
public class PreparedMealController {
    private final CurrentUserService currentUserService;
    private final PreparedMealService preparedMealService;

    @GetMapping
    public List<PreparedMealDtos.PreparedMealResponse> list() {
        return preparedMealService.list(currentUserService.getCurrentUser());
    }

    @PostMapping("/{id}/consume")
    public PreparedMealDtos.PreparedMealResponse consume(@PathVariable UUID id) {
        return preparedMealService.consumePortion(currentUserService.getCurrentUser(), id);
    }

    @PostMapping("/{id}/waste")
    public PreparedMealDtos.PreparedMealResponse waste(@PathVariable UUID id, @RequestParam(required = false) String reason) {
        return preparedMealService.wastePortion(currentUserService.getCurrentUser(), id, reason);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        preparedMealService.delete(currentUserService.getCurrentUser(), id);
    }
}
