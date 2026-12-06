package com.carenest.common.entity;

import java.io.Serializable;

/**
 * Entity mapped to table {@code Criteria}.
 */
public class Criteria implements Serializable {

    private static final long serialVersionUID = 1L;

    private int criteriaId;
    private String criteriaName;
    private String description;

    public Criteria() {
    }

    public Criteria(int criteriaId, String criteriaName, String description) {
        this.criteriaId = criteriaId;
        this.criteriaName = criteriaName;
        this.description = description;
    }

    public int getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(int criteriaId) {
        this.criteriaId = criteriaId;
    }

    public String getCriteriaName() {
        return criteriaName;
    }

    public void setCriteriaName(String criteriaName) {
        this.criteriaName = criteriaName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
