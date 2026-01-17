package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class OrderUpdateDTO {

    public static final int ORDER_STATUS__UNSPECIFIED = 0;
    public static final int ORDER_STATUS__ORDER_SENT = 1;
    public static final int ORDER_STATUS__PENDING_OPEN = 2;
    public static final int ORDER_STATUS__PENDING_CHILD = 3;
    public static final int ORDER_STATUS__OPEN = 4;
    public static final int ORDER_STATUS__PENDING_CANCEL_REPLACE = 5;
    public static final int ORDER_STATUS__PENDING_CANCEL = 6;
    public static final int ORDER_STATUS__FILLED = 7;
    public static final int ORDER_STATUS__CANCELLED = 8;
    public static final int ORDER_STATUS__REJECTED = 9;
    public static final int ORDER_STATUS__PARTIALLY_FILLED = 10;

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("RequestID")
    @Expose
    private Integer requestID;
    @SerializedName("TotalNumMessages")
    @Expose
    private Integer totalNumMessages;
    @SerializedName("MessageNumber")
    @Expose
    private Integer messageNumber;
    @SerializedName("Symbol")
    @Expose
    private String symbol;
    @SerializedName("Exchange")
    @Expose
    private String exchange;
    @SerializedName("PreviousServerOrderID")
    @Expose
    private String previousServerOrderID;
    @SerializedName("ServerOrderID")
    @Expose
    private String serverOrderID;
    @SerializedName("ClientOrderID")
    @Expose
    private String clientOrderId;
    @SerializedName("ExchangeOrderID")
    @Expose
    private String exchangeOrderID;
    @SerializedName("OrderStatus")
    @Expose
    private Integer orderStatus;
    @SerializedName("OrderUpdateReason")
    @Expose
    private Integer orderUpdateReason;
    @SerializedName("OrderType")
    @Expose
    private Integer orderType;
    @SerializedName("BuySell")
    @Expose
    private Integer buySell;
    @SerializedName("Price1")
    @Expose
    private Double price1;
    @SerializedName("Price2")
    @Expose
    private Double price2;
    @SerializedName("TimeInForce")
    @Expose
    private Integer timeInForce;
    @SerializedName("GoodTillDateTime")
    @Expose
    private Long goodTillDateTime;
    @SerializedName("OrderQuantity")
    @Expose
    private Double orderQuantity;
    @SerializedName("FilledQuantity")
    @Expose
    private Double filledQuantity;
    @SerializedName("RemainingQuantity")
    @Expose
    private Double remainingQuantity;
    @SerializedName("AverageFillPrice")
    @Expose
    private Double averageFillPrice;
    @SerializedName("LastFillPrice")
    @Expose
    private Double lastFillPrice;
    @SerializedName("LastFillDateTime")
    @Expose
    private Long LastFillDateTime;
    @SerializedName("LastFillQuantity")
    @Expose
    private Double LastFillQuantity;
    @SerializedName("LastFillExecutionID")
    @Expose
    private String lastFillExecutionID;
    @SerializedName("TradeAccount")
    @Expose
    private String tradeAccount;
    @SerializedName("InfoText")
    @Expose
    private String infoText;
    @SerializedName("NoOrders")
    @Expose
    private Integer noOrders;
    @SerializedName("ParentServerOrderID")
    @Expose
    private String parentServerOrderID;
    @SerializedName("OCOLinkedOrderServerOrderID")
    @Expose
    private String oCOLinkedOrderServerOrderID;
    @SerializedName("OpenOrClose")
    @Expose
    private Integer openOrClose;
    @SerializedName("PreviousClientOrderID")
    @Expose
    private String previousClientOrderID;
    @SerializedName("FreeFormText")
    @Expose
    private String freeFormText;
    @SerializedName("OrderReceivedDateTime")
    @Expose
    private Long orderReceivedDateTime;
    @SerializedName("ExchangeSymbol")
    @Expose
    private String exchangeSymbol;



    public OrderUpdateDTO() {
        this.type = 301;
    }
}
