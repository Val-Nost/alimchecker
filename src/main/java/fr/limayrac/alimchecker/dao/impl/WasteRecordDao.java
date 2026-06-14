package fr.limayrac.alimchecker.dao.impl;

import fr.limayrac.alimchecker.dao.IWasteRecordDao;
import fr.limayrac.alimchecker.domain.AppUser;
import fr.limayrac.alimchecker.domain.WasteRecord;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public class WasteRecordDao extends AbstractDao<WasteRecord, UUID> implements IWasteRecordDao {
    public WasteRecordDao() {
        super(WasteRecord.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WasteRecord> findByOwner(AppUser owner) {
        CriteriaBuilder builder = getBuilder();
        CriteriaQuery<WasteRecord> criteria = builder.createQuery(WasteRecord.class);
        Root<WasteRecord> root = criteria.from(WasteRecord.class);
        criteria.select(root).where(builder.equal(root.get("owner"), owner));
        return createQuery(criteria).getResultList();
    }

    @Override
    public void deleteByOwner(AppUser owner) {
        super.deleteByOwner(owner);
    }
}
