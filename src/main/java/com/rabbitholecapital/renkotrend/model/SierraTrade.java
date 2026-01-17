package com.rabbitholecapital.renkotrend.model;

import com.rabbitholecapital.renkotrend.model.dto.SubmitNewOCOOrderDTO;
import com.rabbitholecapital.renkotrend.model.dto.SubmitNewSingleOrderDTO;
import lombok.Data;

@Data
public class SierraTrade {

    private String uuid;
    private SubmitNewSingleOrderDTO tradeLeg;
    private SubmitNewSingleOrderDTO stopLoss;
    private SubmitNewSingleOrderDTO closeTradeLeg;
    private SubmitNewOCOOrderDTO submitNewOCOOrderDTO;

    public SierraTrade() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SierraTrade)) return false;
        if (!super.equals(o)) return false;

        SierraTrade that = (SierraTrade) o;

        return getUuid() != null ? getUuid().equals(that.getUuid()) : that.getUuid() == null;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (getUuid() != null ? getUuid().hashCode() : 0);
        return result;
    }
}
