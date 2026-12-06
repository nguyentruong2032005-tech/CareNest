package com.carenest.common.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity mapped to junction table {@code CaregiverCriteria}.
 */
public class CaregiverCriteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private int caregiverId;
    private int criteriaId;

    public CaregiverCriteria() {
    }

    public CaregiverCriteria(int caregiverId, int criteriaId) {
        this.caregiverId = caregiverId;
        this.criteriaId = criteriaId;
    }

    public int getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(int caregiverId) {
        this.caregiverId = caregiverId;
    }

    public int getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(int criteriaId) {
        this.criteriaId = criteriaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaregiverCriteria that)) return false;
        return caregiverId == that.caregiverId && criteriaId == that.criteriaId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(caregiverId, criteriaId);
    }
}
