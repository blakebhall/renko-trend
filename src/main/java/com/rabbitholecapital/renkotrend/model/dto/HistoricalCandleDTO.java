package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoricalCandleDTO {

    @SerializedName("hd")
    private HD hd;

    @SerializedName("open")
    private Double open;

    @SerializedName("high")
    private Double high;

    @SerializedName("low")
    private Double low;

    @SerializedName("close")
    private Double close;

    @SerializedName("volume")
    private Integer volume;

    @SerializedName("symbol")
    private String symbol;

}
