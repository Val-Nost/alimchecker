package fr.limayrac.alimchecker.domain;

import java.io.Serializable;

public interface Identifiable<Id extends Serializable> {
    Id getId();

    void setId(Id id);
}
