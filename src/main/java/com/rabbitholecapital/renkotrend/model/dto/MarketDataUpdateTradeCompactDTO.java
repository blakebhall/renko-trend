package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class MarketDataUpdateTradeCompactDTO {

    public static Integer BID = 1;
    public static Integer ASK = 2;

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("SymbolID")
    @Expose
    private Integer symbolId;
    @SerializedName("AtBidOrAsk")
    @Expose
    private Integer atBidOrAsk;
    @SerializedName("Price")
    @Expose
    private Double price;
    @SerializedName("Volume")
    @Expose
    private Integer volume;
    @SerializedName("DateTime")
    @Expose
    private Long dateTime;
    @SerializedName("ExchangeSymbol")
    @Expose
    private String exchangeSymbol;

    public MarketDataUpdateTradeCompactDTO() {
    }
}
