package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.model.TradeDirection;
import com.rabbitholecapital.renkotrend.model.TradeLeg;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RabbitHoleTradeDTO {

    public static final String PENDING_OPEN = "PENDING_OPEN";
    public static final String PENDING_OPEN_FILL = "PENDING_OPEN_FILL";
    public static final String OPEN = "OPEN";
    public static final String PENDING_CLOSE = "PENDING_CLOSE";
    public static final String PENDING_CLOSE_FILL = "PENDING_CLOSE_FILL";
    public static final String SLIPPED = "SLIPPED";
    public static final String CLOSED = "CLOSED";

    @SerializedName("Type")
    @Expose
    private Integer type;
    @SerializedName("TradingSymbol")
    @Expose
    private String tradingSymbol;
    @SerializedName("OpenPrice")
    @Expose
    private Double openPrice;
    @SerializedName("ClosePrice")
    @Expose
    private Double closePrice;
    @SerializedName("StopLossPrice")
    @Expose
    private Double stopLossPrice;
    @SerializedName("takeProfitPrice")
    @Expose
    private Double takeProfitPrice;
    @SerializedName("TradeDirection")
    @Expose
    private TradeDirection tradeDirection;
    @SerializedName("DateTimeLong")
    @Expose
    private Long dateTimeLong;
    @SerializedName("Status")
    @Expose
    private String status;
    @SerializedName("Uuid")
    @Expose
    private String uuid;

    private boolean openLegsCalculated;
    private boolean closeLegsCalculated;
    private List<TradeLeg> openTradeLegList;
    private List<TradeLeg> closeTradeLegList;


    public RabbitHoleTradeDTO() {
        this.type = 11000;
        this.openLegsCalculated = false;
        this.closeLegsCalculated = false;
        this.openTradeLegList = new ArrayList<>();
        this.closeTradeLegList = new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        RabbitHoleTradeDTO that = (RabbitHoleTradeDTO) o;

        if (tradingSymbol != null ? !tradingSymbol.equals(that.tradingSymbol) : that.tradingSymbol != null)
            return false;
        if (tradeDirection != null ? !tradeDirection.equals(that.tradeDirection) : that.tradeDirection != null)
            return false;
        return uuid != null ? uuid.equals(that.uuid) : that.uuid == null;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (tradingSymbol != null ? tradingSymbol.hashCode() : 0);
        result = 31 * result + (tradeDirection != null ? tradeDirection.hashCode() : 0);
        result = 31 * result + (uuid != null ? uuid.hashCode() : 0);
        return result;
    }

    public void compareAndUpdate(RabbitHoleTradeDTO rabbitHoleTradeDTO){

        if(!this.openPrice.equals(rabbitHoleTradeDTO.getOpenPrice())){
            this.openPrice = rabbitHoleTradeDTO.getOpenPrice();
        }
        if((this.closePrice != null && !this.closePrice.equals(rabbitHoleTradeDTO.getClosePrice())) || (this.closePrice == null && rabbitHoleTradeDTO.getClosePrice() != null)){
            this.closePrice = rabbitHoleTradeDTO.getClosePrice();
        }
        if((this.stopLossPrice != null && !this.stopLossPrice.equals(rabbitHoleTradeDTO.getStopLossPrice())) || (this.stopLossPrice == null && rabbitHoleTradeDTO.getStopLossPrice() != null)){
            this.stopLossPrice = rabbitHoleTradeDTO.getStopLossPrice();
        }
        if(!this.status.equals(rabbitHoleTradeDTO.getStatus())){
            this.status = rabbitHoleTradeDTO.getStatus();
        }

    }
}
