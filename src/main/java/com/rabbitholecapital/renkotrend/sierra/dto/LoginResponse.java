package com.rabbitholecapital.renkotrend.sierra.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class LoginResponse {

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("ProtocolVersion")
    @Expose
    private Integer protocolVersion;
    @SerializedName("Result")
    @Expose
    private Integer result;
    @SerializedName("Integer_1")
    @Expose
    private Integer integer1;
    @SerializedName("MarketDepthUpdatesBestBidAndAsk")
    @Expose
    private Integer marketDepthUpdatesBestBidAndAsk;
    @SerializedName("TradingIsSupported")
    @Expose
    private Integer tradingIsSupported;
    @SerializedName("OCOOrdersSupported")
    @Expose
    private Integer oCOOrdersSupported;
    @SerializedName("OrderCancelReplaceSupported")
    @Expose
    private Integer orderCancelReplaceSupported;
    @SerializedName("SecurityDefinitionsSupported")
    @Expose
    private Integer securityDefinitionsSupported;
    @SerializedName("HistoricalPriceDataSupported")
    @Expose
    private Integer historicalPriceDataSupported;
    @SerializedName("ResubscribeWhenMarketDataFeedAvailable")
    @Expose
    private Integer resubscribeWhenMarketDataFeedAvailable;
    @SerializedName("MarketDepthIsSupported")
    @Expose
    private Integer marketDepthIsSupported;
    @SerializedName("OneHistoricalPriceDataRequestPerConnection")
    @Expose
    private Integer oneHistoricalPriceDataRequestPerConnection;
    @SerializedName("BracketOrdersSupported")
    @Expose
    private Integer bracketOrdersSupported;
    @SerializedName("UseIntegerPriceOrderMessages")
    @Expose
    private Integer useIntegerPriceOrderMessages;
    @SerializedName("UsesMultiplePositionsPerSymbolAndTradeAccount")
    @Expose
    private Integer usesMultiplePositionsPerSymbolAndTradeAccount;
    @SerializedName("MarketDataSupported")
    @Expose
    private Integer marketDataSupported;
    @SerializedName("ResultText")
    @Expose
    private String resultText;
    @SerializedName("ReconnectAddress")
    @Expose
    private String reconnectAddress;
    @SerializedName("ServerName")
    @Expose
    private String serverName;
    @SerializedName("SymbolExchangeDelimiter")
    @Expose
    private String symbolExchangeDelimiter;

    public LoginResponse() {
    }
}
