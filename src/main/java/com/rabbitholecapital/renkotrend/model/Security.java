package com.rabbitholecapital.renkotrend.model;

import lombok.Data;

import java.time.ZonedDateTime;
import java.util.*;

@Data
public class Security {

    private String symbol;
    private String tradingSymbol;
    private Map<TimeFrame, LinkedList<Candle>> candleMap;
    private Map<ZonedDateTime, SecurityStatistics> statisticsMap;
    private Trade trade;
    private List<Trade> oldTrades;
    private LinkedList<TrendLine> trendLinesUp;
    private LinkedList<TrendLine> trendLinesDown;
    private LinkedList<TrendLine> brokenTrendLines;

    public Security() {
        this.candleMap = new HashMap<>();
        this.statisticsMap = new HashMap<>();
        this.oldTrades = new LinkedList<>();
        this.trendLinesUp = new LinkedList<>();
        this.trendLinesDown = new LinkedList<>();
        this.brokenTrendLines = new LinkedList<>();
    }

    public void removeBrokenTrendLines(TrendLineDirection trendLineDirection) {
        LinkedList<TrendLine> trendlines = null;
        if(trendLineDirection == TrendLineDirection.UP) {
            trendlines = this.trendLinesUp;
        } else {
            trendlines = this.trendLinesDown;
        }
        for (Iterator<TrendLine> iterator = trendlines.iterator(); iterator.hasNext(); ) {
            TrendLine trendLine = iterator.next();
            if (trendLine.getBroken()) {
                brokenTrendLines.add(trendLine);
                iterator.remove();
            }
        }
    }

}
