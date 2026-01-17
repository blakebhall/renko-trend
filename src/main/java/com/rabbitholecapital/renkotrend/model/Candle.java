package com.rabbitholecapital.renkotrend.model;

import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class Candle {

    private String id;
    private Long candleId;
    private ZonedDateTime dateOpen;
    private TimeFrame timeFrame;
    private Double open;
    private Double high;
    private Double low;
    private Double close;
    private Integer volume;
    private Integer ticks;

    public Candle() {
        this.ticks = 0;
        this.volume = 0;
    }

    public void addPrice(Double price) {
        if(open == null) {
            open = price;
        }
        if(high == null || high < price) {
            high = price;
        }
        if(low == null || low > price) {
            low = price;
        }
        close = price;
        ticks = ticks + 1;
    }

    public void update(HistoricalCandleDTO historicalCandleDTO) {
        addPrice(historicalCandleDTO.getClose());
        this.volume = this.volume + historicalCandleDTO.getVolume();
    }

    public CandleType getPriceAction() {
        double body = Math.abs(close - open);
        double range = high - low;
        double upperWick = high - Math.max(open, close);
        double lowerWick = Math.min(open, close) - low;

        if (range == 0) {
            return CandleType.FLAT;
        }

        // Define thresholds relative to range
        double smallBodyThreshold = range * 0.1;  // 10% of range
        double longWickThreshold  = range * 0.5;  // 50% of range

        // Doji
        if (body <= smallBodyThreshold) {
            //"Doji (indecision)"
            return CandleType.DOJI;
        }

        if (close > open) {
            // Bullish
            if (lowerWick > longWickThreshold) {
                return CandleType.BULLISH_HAMMER;
            } else if (upperWick > longWickThreshold) {
                return CandleType.BULLISH_INVERTED_HAMMER;
            } else {
                return CandleType.BULLISH;
            }
        } else {
            // Bearish
            if (upperWick > longWickThreshold) {
                return CandleType.BEARISH_SHOOTING_STAR;
            } else if (lowerWick > longWickThreshold) {
                return CandleType.BEARISH_HANGING_MAN;
            } else {
                return CandleType.BEARISH;
            }
        }
    }

    public Double getBodyHigh() {
        if(open != null && close != null) {
            return Math.max(open, close);
        }
        return null;
    }

    public Double getBodyLow() {
        if(open != null && close != null) {
            return Math.min(open, close);
        }
        return null;
    }
}
