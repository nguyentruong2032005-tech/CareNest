package com.carenest.common.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity mapped to junction table {@code CaregiverServices}.
 */
public class CaregiverService implements Serializable {

    private static final long serialVersionUID = 1L;

    private int caregiverId;
    private int serviceId;

    public CaregiverService() {
    }

    public CaregiverService(int caregiverId, int serviceId) {
        this.caregiverId = caregiverId;
        this.serviceId = serviceId;
    }

    public int getCaregiverId() {
        return caregiverId;
    }

    public void setCaregiverId(int caregiverId) {
        this.caregiverId = caregiverId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaregiverService that)) return false;
        return caregiverId == that.caregiverId && serviceId == that.serviceId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(caregiverId, serviceId);
    }
}
