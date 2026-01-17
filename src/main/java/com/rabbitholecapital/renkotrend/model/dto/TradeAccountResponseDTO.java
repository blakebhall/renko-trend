package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class TradeAccountResponseDTO {

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("TotalNumberMessages")
    @Expose
    private Integer totalNumberMessages;
    @SerializedName("TradeAccount")
    @Expose
    private String tradeAccount;
    @SerializedName("RequestID")
    @Expose
    private Integer requestId;

    public TradeAccountResponseDTO() {
        this.type = 401;
    }
}
