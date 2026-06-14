package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.PreparedMeal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PreparedMealRepository extends JpaRepository<PreparedMeal, UUID> {
    List<PreparedMeal> findByOwnerOrderByConsumeByDateAsc(AppUser owner);
    Optional<PreparedMeal> findByIdAndOwner(UUID id, AppUser owner);
    void deleteByOwner(AppUser owner);
}
