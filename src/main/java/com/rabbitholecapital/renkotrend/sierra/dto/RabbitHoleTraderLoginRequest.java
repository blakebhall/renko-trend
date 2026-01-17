package com.rabbitholecapital.renkotrend.sierra.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class RabbitHoleTraderLoginRequest {

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("publicKey")
    @Expose
    private String publicKey;
    @SerializedName("privateKey")
    @Expose
    private String privateKey;


    public RabbitHoleTraderLoginRequest() {
        this.type = 10000;
    }
}
