package com.rabbitholecapital.renkotrend.model;

import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class SymbolMetaData {

    @SerializedName("symbol")
    private String symbol;
    @SerializedName("expiration")
    private String expirationDate;

    public ZonedDateTime getExpirationDateZDT(){
        return DateUtil.parseSymbolDate(this.expirationDate);
    }

}
