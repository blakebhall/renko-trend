package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Data
public class SubmitNewOCOOrderDTO {

    public static final int ORDER_TYPE__UNSET = 0;
    public static final int ORDER_TYPE__MARKET = 1;
    public static final int ORDER_TYPE__LIMIT = 2;
    public static final int ORDER_TYPE__STOP = 3;
    public static final int ORDER_TYPE__STOP_LIMIT = 4;
    public static final int ORDER_TYPE__MARKET_IF_TOUCHED = 5;

    public static final int BUY_SELL_UNSET = 0;
    public static final int BUY = 1;
    public static final int SELL = 2;

    public static final int TIME_IN_FORCE__UNSET = 0;
    public static final int TIME_IN_FORCE__DAY = 1;
    public static final int TIME_IN_FORCE__GOOD_TILL_CANCELLED = 2;
    public static final int TIME_IN_FORCE__GOOD_TILL_DATE_TIME = 3;
    public static final int TIME_IN_FORCE__IMMEDIATE_OR_CANCEL = 4;
    public static final int TIME_IN_FORCE__ALL_OR_NONE = 5;
    public static final int TIME_IN_FORCE__FILL_OR_KILL = 6;

    public static final int OPEN_CLOSE_TRADE__UNSET = 0;
    public static final int OPEN_CLOSE_TRADE__OPEN = 1;
    public static final int OPEN_CLOSE_TRADE__CLOSE = 2;

    public static final int PARTIAL_FILL__UNSET = 0;
    public static final int PARTIAL_FILL__HANDLING_REDUCE_QUANTITY = 2;
    public static final int PARTIAL_FILL__HANDLING_IMMEDIATE_CANCEL = 2;

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("Symbol")
    @Expose
    private String symbol;
    @SerializedName("Exchange")
    @Expose
    private String exchange;
    @SerializedName("ClientOrderID_1")
    @Expose
    private String clientOrderId_1;
    @SerializedName("OrderType_1")
    @Expose
    private Integer orderType_1;
    @SerializedName("BuySell_1")
    @Expose
    private Integer buySell_1;
    @SerializedName("Price1_1")
    @Expose
    private Double price1_1;
    @SerializedName("Price2_1")
    @Expose
    private Double price2_1;
    @SerializedName("Quantity_1")
    @Expose
    private Double quantity_1;
    @SerializedName("ClientOrderID_2")
    @Expose
    private String clientOrderId_2;
    @SerializedName("OrderType_2")
    @Expose
    private Integer orderType_2;
    @SerializedName("BuySell_2")
    @Expose
    private Integer buySell_2;
    @SerializedName("Price1_2")
    @Expose
    private Double price1_2;
    @SerializedName("Price2_2")
    @Expose
    private Double price2_2;
    @SerializedName("Quantity_2")
    @Expose
    private Double quantity_2;
    @SerializedName("TimeInForce")
    @Expose
    private Integer timeInForce;
    @SerializedName("GoodTillDateTime")
    @Expose
    private Long goodTillDateTime;
    @SerializedName("TradeAccount")
    @Expose
    private String tradeAccount;
    @SerializedName("IsAutomatedOrder")
    @Expose
    private Integer isAutomatedOrder;
    @SerializedName("ParentTriggerClientOrderID")
    @Expose
    private String parentTriggerClientOrderID;
    @SerializedName("FreeFormText")
    @Expose
    private String FreeFormText;
    @SerializedName("OpenOrClose")
    @Expose
    private Integer openOrClose;
    @SerializedName("PartialFillHandling")
    @Expose
    private Integer partialFillHandling;

    private transient ZonedDateTime lastSubmissionDateTime;

    public SubmitNewOCOOrderDTO() {
        this.type = 201;
    }


    public boolean submitTrade(){
        Instant instant = Instant.now();
        ZonedDateTime currentTime = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
        if(this.lastSubmissionDateTime == null){
            return true;
        }else if(currentTime.isAfter(this.lastSubmissionDateTime.plusSeconds(60))){
            return true;
        }
        return false;
    }

}
