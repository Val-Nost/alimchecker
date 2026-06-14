package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.WasteRecord;

import java.util.List;
import java.util.UUID;

public interface IWasteRecordDao extends IAbstractDao<WasteRecord, UUID> {
    List<WasteRecord> findByOwner(AppUser owner);

    void deleteByOwner(AppUser owner);
}
