package fr.limayrac.alimchecker.dao;

import fr.limayrac.alimchecker.domain.Identifiable;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public interface IAbstractDao<Business extends Identifiable<Id>, Id extends Serializable> {
    Optional<Business> findById(Id id);

    Business saveOrUpdate(Business entity);

    boolean delete(Business entity);

    List<Business> findAll();

    void saveOrUpdateAll(Iterable<Business> entities);

    boolean deleteAll(Iterable<Business> entities);

    void flush();
}
