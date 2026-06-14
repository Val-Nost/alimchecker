package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;

import java.util.Optional;
import java.util.UUID;

public interface IAppUserDao extends IAbstractDao<AppUser, UUID> {
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
