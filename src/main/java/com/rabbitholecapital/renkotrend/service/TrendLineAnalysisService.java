package com.rabbitholecapital.renkotrend.service;

import com.rabbitholecapital.renkotrend.exception.EndOfCandlesException;
import com.rabbitholecapital.renkotrend.model.*;
import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.LinkedList;

@Service
@Slf4j
public class TrendLineAnalysisService {

    public void runTopDownAnalysis(String symbol){
        for (TimeFrame timeFrame : TimeFrame.values()) {
            log.atInfo().log("Running Top Down Analysis for " + symbol + " on " + timeFrame);
            boolean keepAnalyzing = true;
            for(TrendLineDirection trendLineDirection : TrendLineDirection.values()) {
                keepAnalyzing = true;
                while(keepAnalyzing) {
                    try {
                        determineTrendLine(symbol, timeFrame, trendLineDirection);
                    } catch (EndOfCandlesException e) {
                        log.atInfo().log("No further trend lines can be determined for " + symbol + " on " + timeFrame + " in direction " + trendLineDirection);
                        break;
                    } finally {
                        determineIfTrendLineBroken(symbol, timeFrame, trendLineDirection);
                    }
                }
            }
            SecurityManager.getInstance().getSecurities().get(symbol).removeBrokenTrendLines(TrendLineDirection.UP);
            SecurityManager.getInstance().getSecurities().get(symbol).removeBrokenTrendLines(TrendLineDirection.DOWN);
            //todo, need to figure out the weekly analysis



            log.atInfo().log("--------------------------------------------------");
            log.atInfo().log("Time Frame: " + timeFrame + " for " + symbol + " has completed analysis.");
            log.atInfo().log("--------------------------------------------------");

        }
    }

    protected Candle determineHighLowCandle(LinkedList<Candle> candles, TrendLineDirection trendLineDirection, ZonedDateTime afterDate) throws EndOfCandlesException {
        Candle targetCandle = null;
        Candle currentCandle = null;
        for(int i = (candles.size() - 1); i >= 0; i--) {
            currentCandle = candles.get(i);
            if(afterDate != null && !currentCandle.getDateOpen().isAfter(afterDate)) {
                continue;
            }
            if(targetCandle == null) {
                targetCandle = currentCandle;
            }
            if(trendLineDirection == TrendLineDirection.UP) {
                if(targetCandle.getLow() > currentCandle.getLow()) {
                    targetCandle = currentCandle;
                }
            } else {
                if(targetCandle.getHigh() < currentCandle.getHigh()) {
                    targetCandle = currentCandle;
                }
            }
        }
        if(targetCandle.getCandleId() == candles.getFirst().getCandleId()) {
            throw new EndOfCandlesException("Reached the end of available candles");
        }
        return targetCandle;
    }

    protected void determineTrendLine(String symbol, TimeFrame timeFrame, TrendLineDirection trendLineDirection) throws EndOfCandlesException {
        LinkedList<Candle> candles = SecurityManager.getInstance().getSecurities().get(symbol).getCandleMap().get(timeFrame);

        Candle candleA = null;
        if(trendLineDirection == TrendLineDirection.UP && SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesUp().isEmpty()) {
            //determine candle A
            candleA = determineHighLowCandle(candles, trendLineDirection, null);
        } else if(trendLineDirection == TrendLineDirection.DOWN && SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesDown().isEmpty()) {
            //determine candle A
            candleA = determineHighLowCandle(candles, trendLineDirection, null);
        }

        ZonedDateTime candleBDateAfter = null;
        if(candleA != null) {
            candleBDateAfter = candleA.getDateOpen();
        }
        if(trendLineDirection == TrendLineDirection.UP && !SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesUp().isEmpty()) {
            TrendLine oldTrendLine = SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesUp().getLast();
            if(!oldTrendLine.getTimeFrame().equals(timeFrame)) {
                realignTrendLineCandles(symbol, timeFrame, trendLineDirection);
            }
            if(oldTrendLine.getBroken()) {
                candleA = oldTrendLine.getStartCandle();
            } else {
                candleA = oldTrendLine.getCandleB();
            }
            candleBDateAfter = oldTrendLine.getCandleB().getDateOpen();
        } else if(trendLineDirection == TrendLineDirection.DOWN && !SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesDown().isEmpty()) {
            TrendLine oldTrendLine = SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesDown().getLast();
            if(oldTrendLine.getBroken()) {
                candleA = oldTrendLine.getStartCandle();
            } else {
                candleA = oldTrendLine.getCandleB();
            }
            candleBDateAfter = oldTrendLine.getCandleB().getDateOpen();
        }


        Candle candleB = null;
        try {
            candleB = determineHighLowCandle(candles, trendLineDirection, candleBDateAfter);
        } catch (EndOfCandlesException e) {
            log.atInfo().log("No further candles available to determine Trend Line for " + symbol + " on " + timeFrame + " in direction " + trendLineDirection);
            throw new EndOfCandlesException("No further candles available to determine Trend Line for " + symbol + " on " + timeFrame + " in direction " + trendLineDirection);
        }


        TrendLine trendLineUp = new TrendLine();
        trendLineUp.setDirection(trendLineDirection);
        trendLineUp.setSymbol(symbol);
        trendLineUp.setTimeFrame(timeFrame);
        trendLineUp.setStartCandle(candleA);
        trendLineUp.setCandleB(candleB);
        if(trendLineDirection == TrendLineDirection.UP) {
            SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesUp().add(trendLineUp);
        } else {
            SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesDown().add(trendLineUp);
        }

        log.atInfo().log("Initial Trend Lines Determined for " + symbol + " on " + timeFrame);
    }

    private void realignTrendLineCandles(String symbol, TimeFrame timeFrame, TrendLineDirection trendLineDirection) {
        //todo, loop through each Trendline and figure out the correct lower timeframe candle for the A and B candles to attach to
    }

    protected void determineIfTrendLineBroken(String symbol, TimeFrame timeFrame, TrendLineDirection trendLineDirection) {

        LinkedList<Candle> candles = SecurityManager.getInstance().getSecurities().get(symbol).getCandleMap().get(timeFrame);
        TrendLine trendLine = null;
        if(trendLineDirection == TrendLineDirection.UP && !SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesUp().isEmpty()) {
            trendLine = SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesUp().getLast();
        } else if(trendLineDirection == TrendLineDirection.DOWN && !SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesDown().isEmpty()) {
            trendLine = SecurityManager.getInstance().getSecurities().get(symbol).getTrendLinesDown().getLast();
        }

        //stop trend lines that both candles are together
        if(trendLine.getStartCandle().getCandleId() == (trendLine.getCandleB().getCandleId() - 1)) {
            trendLine.setBroken(true);
            return;
        }

        Candle candle = null;
        for(int i = (candles.size() - 1); i >= 0; i--) {
            candle = candles.get(i);
            if(candle.getCandleId() <= trendLine.getStartCandle().getCandleId()) {
                continue;
            }

            if(trendLine.getDirection() == TrendLineDirection.UP) {
                Double trendLineValueAtCandle = trendLine.getStartCandle().getLow() + (trendLine.getSlope() * (candle.getCandleId() - trendLine.getStartCandle().getCandleId()));
                if(candle.getLow() < trendLineValueAtCandle) {
                    log.atInfo().log("Trend Line Broken to the Downside at Candle " + candle.getCandleId() + " on " + candle.getDateOpen() + " for " + trendLine.getSymbol() + " on " + trendLine.getTimeFrame());
                    trendLine.setBroken(true);
                    trendLine.setBrokenCandle(candle);
                    break;
                }
            } else {
                Double trendLineValueAtCandle = trendLine.getStartCandle().getHigh() + (trendLine.getSlope() * (candle.getCandleId() - trendLine.getStartCandle().getCandleId()));
                if (candle.getHigh() > trendLineValueAtCandle) {
                    log.atInfo().log("Trend Line Broken to the Upside at Candle " + candle.getCandleId() + " on " + candle.getDateOpen() + " for " + trendLine.getSymbol() + " on " + trendLine.getTimeFrame());
                    trendLine.setBroken(true);
                    trendLine.setBrokenCandle(candle);
                    break;
                }
            }

        }
    }

}
