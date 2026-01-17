package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class SecurityDefinitionResponseDTO {

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("RequestID")
    @Expose
    private Integer requestId;
    @SerializedName("SecurityType")
    @Expose
    private Integer securityType;
    @SerializedName("MinPriceIncrement")
    @Expose
    private Double minPriceIncrement;
    @SerializedName("PriceDisplayFormat")
    @Expose
    private Double priceDisplayFormat;
    @SerializedName("CurrencyValuePerIncrement")
    @Expose
    private Double currencyValuePerIncrement;
    @SerializedName("IsFinalMessage")
    @Expose
    private Integer isFinalMessage;
    @SerializedName("FloatToIntPriceMultiplier")
    @Expose
    private Double floatToIntPriceMultiplier;
    @SerializedName("IntToFloatPriceDivisor")
    @Expose
    private Double intToFloatPriceDivisor;
    @SerializedName("UpdatesBidAskOnly")
    @Expose
    private Integer updatesBidAskOnly;
    @SerializedName("StrikePrice")
    @Expose
    private Double strikePrice;
    @SerializedName("PutOrCall")
    @Expose
    private Double putOrCall;
    @SerializedName("ShortInterest")
    @Expose
    private Integer shortInterest;
    @SerializedName("SecurityExpirationDate")
    @Expose
    private Integer securityExpirationDate;
    @SerializedName("BuyRolloverInterest")
    @Expose
    private Integer buyRolloverInterest;
    @SerializedName("SellRolloverInterest")
    @Expose
    private Integer sellRolloverInterest;
    @SerializedName("EarningsPerShare")
    @Expose
    private Double earningsPerShare;
    @SerializedName("SharesOutstanding")
    @Expose
    private Integer sharesOutstanding;
    @SerializedName("IntToFloatQuantityDivisor")
    @Expose
    private Integer intToFloatQuantityDivisor;
    @SerializedName("HasMarketDepthData")
    @Expose
    private Integer hasMarketDepthData;
    @SerializedName("DisplayPriceMultiplier")
    @Expose
    private Float displayPriceMultiplier;
    @SerializedName("Symbol")
    @Expose
    private String symbol;
    @SerializedName("Exchange")
    @Expose
    private String exchange;
    @SerializedName("Description")
    @Expose
    private String description;
    @SerializedName("UnderlyingSymbol")
    @Expose
    private String underlyingSymbol;
    @SerializedName("ExchangeSymbol")
    @Expose
    private String exchangeSymbol;

    public SecurityDefinitionResponseDTO() {
        this.type = 507;
    }
}
