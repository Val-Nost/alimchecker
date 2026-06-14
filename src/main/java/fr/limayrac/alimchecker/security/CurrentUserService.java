package fr.limayrac.alimchecker.security;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserService {
    private final AppUserRepository users;

    public AppUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("No authenticated user");
        }
        return users.findById(UUID.fromString(authentication.getName()))
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }
}
