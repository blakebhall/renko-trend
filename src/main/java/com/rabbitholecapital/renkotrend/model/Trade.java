package com.rabbitholecapital.renkotrend.model;

import lombok.Data;

import java.time.ZonedDateTime;
import java.util.UUID;

@Data
public class Trade {

    private String uuid;
    private ZonedDateTime detectionDate;
    private ZonedDateTime openDateTime;
    private ZonedDateTime closedDateTime;
    private Candle candleA;
    private Candle candleB;
    private Candle candleC;
    private Candle detectionCandle;
    private Candle retestCandle;
    private Double openPrice;
    private Double stopLossPrice;
    private Double targetPrice;
    private Double closedPrice;
    private TradeStatus tradeStatus;
    private TradeDirection tradeDirection;
    private String notes;
    private Double gapHigh;
    private Double gapLow;
    private String symbol;
    private String tradingSymbol;
    private Double gap;
    private Double estimatedStopLossPrice;
    private boolean inverted = false;

    public Trade() {
        this.uuid = UUID.randomUUID().toString();
        this.tradeStatus = TradeStatus.DETECTED;
    }

    public void calculateGap() {
        if(tradeDirection == TradeDirection.SHORT) {
            this.gapHigh = candleA.getLow();
            this.gapLow = candleC.getHigh();
        } else if(tradeDirection == TradeDirection.LONG) {
            this.gapLow = candleA.getHigh();
            this.gapHigh = candleC.getLow();
        }
        this.gap = this.gapHigh - this.gapLow;
    }

    public Double getProfitLoss() {
        if(this.tradeStatus == TradeStatus.CLOSED || this.tradeStatus == TradeStatus.CLOSED_STOP_LOSS || this.tradeStatus == TradeStatus.CLOSED_END_OF_DAY) {
            if(this.tradeDirection == TradeDirection.LONG) {
                return this.closedPrice - this.openPrice;
            } else if(this.tradeDirection == TradeDirection.SHORT) {
                return this.openPrice - this.closedPrice;
            }
        }
        return 0d;
    }

    public String getTradingSymbol() {
        return "MNQZ25_FUT_CME";
    }
}
