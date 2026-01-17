package com.rabbitholecapital.renkotrend.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class TradeLeg {

    @SerializedName("Uuid")
    @Expose
    private String uuid;
    @SerializedName("TradeUuid")
    @Expose
    private String tradeUuid;
    @SerializedName("TradingSymbol")
    @Expose
    private String tradingSymbol;
    @SerializedName("Quantity")
    @Expose
    private Double quantity;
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
    @SerializedName("DateOpen")
    @Expose
    private Long dateOpen;
    @SerializedName("DateClose")
    @Expose
    private Long dateClose;
    @SerializedName("DateTimeLong")
    @Expose
    private Long dateTimeLong;
    @SerializedName("Status")
    @Expose
    private String status;
    @SerializedName("BrokerageAccountNumber")
    @Expose
    private String brokerageAccountNumber;

    private String stopLossUuid;
    private String takeProfitUuid;

    public TradeLeg() {

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TradeLeg)) return false;
        if (!super.equals(o)) return false;

        TradeLeg tradeLeg = (TradeLeg) o;

        if (getUuid() != null ? !getUuid().equals(tradeLeg.getUuid()) : tradeLeg.getUuid() != null) return false;
        if (getTradeUuid() != null ? !getTradeUuid().equals(tradeLeg.getTradeUuid()) : tradeLeg.getTradeUuid() != null)
            return false;
        if (getTradingSymbol() != null ? !getTradingSymbol().equals(tradeLeg.getTradingSymbol()) : tradeLeg.getTradingSymbol() != null)
            return false;
        if (getTradeDirection() != null ? !getTradeDirection().equals(tradeLeg.getTradeDirection()) : tradeLeg.getTradeDirection() != null)
            return false;
        if (getDateTimeLong() != null ? !getDateTimeLong().equals(tradeLeg.getDateTimeLong()) : tradeLeg.getDateTimeLong() != null)
            return false;
        return getBrokerageAccountNumber() != null ? getBrokerageAccountNumber().equals(tradeLeg.getBrokerageAccountNumber()) : tradeLeg.getBrokerageAccountNumber() == null;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (getUuid() != null ? getUuid().hashCode() : 0);
        result = 31 * result + (getTradeUuid() != null ? getTradeUuid().hashCode() : 0);
        result = 31 * result + (getTradingSymbol() != null ? getTradingSymbol().hashCode() : 0);
        result = 31 * result + (getTradeDirection() != null ? getTradeDirection().hashCode() : 0);
        result = 31 * result + (getDateTimeLong() != null ? getDateTimeLong().hashCode() : 0);
        result = 31 * result + (getBrokerageAccountNumber() != null ? getBrokerageAccountNumber().hashCode() : 0);
        return result;
    }
}
