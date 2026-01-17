package com.rabbitholecapital.renkotrend.model;

import lombok.Data;

@Data
public class TrendLine {

    private String symbol;
    private TrendLineDirection direction;
    private TimeFrame timeFrame;
    private Candle startCandle;
    private Candle candleB;
    private Boolean broken;
    private Candle brokenCandle;

    public TrendLine() {
        this.broken = false;
    }

    public Double getSlope() {
        Double deltaY = null;
        if(this.getDirection() == TrendLineDirection.UP) {
            deltaY = candleB.getLow() - startCandle.getLow();
        } else {
            deltaY = candleB.getHigh() - startCandle.getHigh();
        }
        Double deltaX = (double) (candleB.getCandleId() - startCandle.getCandleId());
        return deltaY / deltaX;
    }


}
