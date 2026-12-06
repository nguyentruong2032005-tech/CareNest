package com.carenest.common.entity;

import java.io.Serializable;

/**
 * Entity mapped to table {@code ServiceSOPSteps}.
 */
public class ServiceSOPStep implements Serializable {

    private static final long serialVersionUID = 1L;

    private int sopStepId;
    private int serviceId;
    private int stepOrder;
    private String stepTitle;
    private String stepDescription;
    /** Maps to column {@code is_required}. */
    private boolean required;

    public ServiceSOPStep() {
    }

    public int getSopStepId() {
        return sopStepId;
    }

    public void setSopStepId(int sopStepId) {
        this.sopStepId = sopStepId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(int stepOrder) {
        this.stepOrder = stepOrder;
    }

    public String getStepTitle() {
        return stepTitle;
    }

    public void setStepTitle(String stepTitle) {
        this.stepTitle = stepTitle;
    }

    public String getStepDescription() {
        return stepDescription;
    }

    public void setStepDescription(String stepDescription) {
        this.stepDescription = stepDescription;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }
}
