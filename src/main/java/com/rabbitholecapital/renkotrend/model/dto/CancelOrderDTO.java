package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class CancelOrderDTO {

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("ServerOrderID")
    @Expose
    private String serverOrderID;
    @SerializedName("ClientOrderID")
    @Expose
    private String clientOrderID;


    public CancelOrderDTO() {
        this.type = 203;
    }

}
