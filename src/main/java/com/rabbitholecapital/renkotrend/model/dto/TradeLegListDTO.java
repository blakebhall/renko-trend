package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.model.TradeLeg;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TradeLegListDTO {

    @SerializedName("Uuid")
    @Expose
    private String uuid;
    @SerializedName("TradeLegList")
    @Expose
    private List<TradeLeg> tradeLegList;
    @SerializedName("DateTimeLong")
    @Expose
    private Long dateTimeLong;
    @SerializedName("SystemStatus")
    @Expose
    private String systemStatus;


    public TradeLegListDTO() {
        this.tradeLegList = new ArrayList<>();
    }
}
