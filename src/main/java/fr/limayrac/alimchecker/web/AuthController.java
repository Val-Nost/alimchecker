package fr.limayrac.alimchecker.web;

import fr.limayrac.alimchecker.security.CurrentUserService;
import fr.limayrac.alimchecker.service.AuthService;
import fr.limayrac.alimchecker.web.dto.AuthDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final CurrentUserService currentUserService;

    @PostMapping("/auth/register")
    public AuthDtos.AuthResponse register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/auth/login")
    public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/auth/logout")
    public void logout() {
        // Stateless JWT logout: the client removes the token.
    }

    @GetMapping("/me")
    public AuthDtos.UserResponse me() {
        return authService.toResponse(currentUserService.getCurrentUser());
    }

    @PutMapping("/me")
    public AuthDtos.UserResponse updateProfile(@RequestBody AuthDtos.UpdateProfileRequest request) {
        return authService.updateProfile(currentUserService.getCurrentUser(), request);
    }

    @DeleteMapping("/me")
    public void deleteAccount() {
        authService.deleteAccount(currentUserService.getCurrentUser());
    }
}
