package fr.limayrac.alimchecker.repository;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.WasteRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WasteRecordRepository extends JpaRepository<WasteRecord, UUID> {
    List<WasteRecord> findByOwner(AppUser owner);
    void deleteByOwner(AppUser owner);
}
