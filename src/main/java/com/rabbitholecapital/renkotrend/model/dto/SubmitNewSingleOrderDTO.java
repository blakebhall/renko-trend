package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Data
public class SubmitNewSingleOrderDTO {

    public static final int ORDER_TYPE__UNSET = 0;
    public static final int ORDER_TYPE__MARKET = 1;
    public static final int ORDER_TYPE__LIMIT = 2;
    public static final int ORDER_TYPE__STOP = 3;
    public static final int ORDER_TYPE__STOP_LIMIT = 4;
    public static final int ORDER_TYPE__MARKET_IF_TOUCHED = 5;
    public static final int ORDER_TYPE__LIMIT_IF_TOUCHED  = 5;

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

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("Symbol")
    @Expose
    private String symbol;
    @SerializedName("Exchange")
    @Expose
    private String exchange;
    @SerializedName("ClientOrderID")
    @Expose
    private String clientOrderId;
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
    @SerializedName("Quantity")
    @Expose
    private Double quantity;
    @SerializedName("TradeAccount")
    @Expose
    private String tradeAccount;
    @SerializedName("IsAutomatedOrder")
    @Expose
    private Integer isAutomatedOrder;
    @SerializedName("IsParentOrder")
    @Expose
    private Integer isParentOrder;
    @SerializedName("FreeFormText")
    @Expose
    private String FreeFormText;
    @SerializedName("OpenOrClose")
    @Expose
    private Integer openOrClose;

    private transient Integer orderStatus;
    private transient String serverOrderId;
    private transient ZonedDateTime lastSubmissionDateTime;

    public SubmitNewSingleOrderDTO() {
        this.type = 208;
        this.orderStatus = OrderUpdateDTO.ORDER_STATUS__UNSPECIFIED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubmitNewSingleOrderDTO)) return false;

        SubmitNewSingleOrderDTO that = (SubmitNewSingleOrderDTO) o;

        if (type != null ? !type.equals(that.type) : that.type != null) return false;
        if (symbol != null ? !symbol.equals(that.symbol) : that.symbol != null) return false;
        if (clientOrderId != null ? !clientOrderId.equals(that.clientOrderId) : that.clientOrderId != null)
            return false;
        if (orderType != null ? !orderType.equals(that.orderType) : that.orderType != null) return false;
        if (quantity != null ? !quantity.equals(that.quantity) : that.quantity != null) return false;
        if (tradeAccount != null ? !tradeAccount.equals(that.tradeAccount) : that.tradeAccount != null) return false;
        return isAutomatedOrder != null ? isAutomatedOrder.equals(that.isAutomatedOrder) : that.isAutomatedOrder == null;
    }

    @Override
    public int hashCode() {
        int result = type != null ? type.hashCode() : 0;
        result = 31 * result + (symbol != null ? symbol.hashCode() : 0);
        result = 31 * result + (clientOrderId != null ? clientOrderId.hashCode() : 0);
        result = 31 * result + (orderType != null ? orderType.hashCode() : 0);
        result = 31 * result + (quantity != null ? quantity.hashCode() : 0);
        result = 31 * result + (tradeAccount != null ? tradeAccount.hashCode() : 0);
        result = 31 * result + (isAutomatedOrder != null ? isAutomatedOrder.hashCode() : 0);
        return result;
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
