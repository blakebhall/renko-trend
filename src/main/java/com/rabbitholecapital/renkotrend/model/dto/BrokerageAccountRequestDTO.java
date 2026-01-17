package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class BrokerageAccountRequestDTO {

    @SerializedName("privateKey")
    @Expose
    private String privateKey;
    @SerializedName("publicKey")
    @Expose
    private String publicKey;

    public BrokerageAccountRequestDTO() {
    }
}
