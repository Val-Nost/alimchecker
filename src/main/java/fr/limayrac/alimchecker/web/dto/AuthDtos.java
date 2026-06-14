package fr.limayrac.alimchecker.web.dto;

import fr.limayrac.alimchecker.domain.enums.ActivityLevel;
import fr.limayrac.alimchecker.domain.enums.DietType;
import fr.limayrac.alimchecker.domain.enums.Sex;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8) String password,
            @NotBlank String username
    ) {
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
    }

    public record AuthResponse(String token, UserResponse user) {
    }

    public record UpdateProfileRequest(
            String username,
            LocalDate dateOfBirth,
            Sex sex,
            Integer heightCm,
            BigDecimal weightKg,
            ActivityLevel activityLevel,
            DietType dietType,
            String allergies,
            String intolerances
    ) {
    }

    public record UserResponse(
            UUID id,
            String email,
            String username,
            LocalDate dateOfBirth,
            Sex sex,
            Integer heightCm,
            BigDecimal weightKg,
            ActivityLevel activityLevel,
            DietType dietType,
            String allergies,
            String intolerances
    ) {
    }
}
