package com.rabbitholecapital.renkotrend.service;

import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import com.rabbitholecapital.renkotrend.model.Candle;
import com.rabbitholecapital.renkotrend.model.Security;
import com.rabbitholecapital.renkotrend.model.SecurityStatistics;
import com.rabbitholecapital.renkotrend.model.TimeFrame;
import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedList;

@Slf4j
@Service
public class MarketDataService {

    private final TrendLineAnalysisService trendLineAnalysisService;

    public MarketDataService(TrendLineAnalysisService trendLineAnalysisService) {
        this.trendLineAnalysisService = trendLineAnalysisService;
    }

    public void processCandle(HistoricalCandleDTO historicalCandleDTO) {
        String symbol = historicalCandleDTO.getSymbol();
        Security security = SecurityManager.getInstance().getSecurities().get(symbol);
        if(security == null) {
            security = new Security();
            security.setSymbol(symbol);
            SecurityManager.getInstance().getSecurities().put(symbol, security);
        }

        addToCandles(historicalCandleDTO, security, TimeFrame.FIFTEEN_MIN);
        addToCandles(historicalCandleDTO, security, TimeFrame.FIVE_MIN);
        addToCandles(historicalCandleDTO, security, TimeFrame.ONE_MIN);
        if(security.getCandleMap().get(TimeFrame.ONE_MIN).size() > 1) {
            updateDailyHighLow(historicalCandleDTO, security);
        }
    }

    public void clearSecurities() {
        SecurityManager.getInstance().getSecurities().clear();
        log.atInfo().log("Cleared Securities");
    }

    private void updateDailyHighLow(HistoricalCandleDTO historicalCandleDTO, Security security) {
        ZonedDateTime startOfTradingDay = DateUtil.getMarketOpenDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(13).withMinute(30));
        if(historicalCandleDTO.getHigh() > security.getStatisticsMap().get(startOfTradingDay).getHigh()) {
            security.getStatisticsMap().get(startOfTradingDay).setHigh(historicalCandleDTO.getHigh());
        }
        if(historicalCandleDTO.getLow() < security.getStatisticsMap().get(startOfTradingDay).getLow()) {
            security.getStatisticsMap().get(startOfTradingDay).setLow(historicalCandleDTO.getLow());
        }
    }

    protected void addToCandles(HistoricalCandleDTO historicalCandleDTO, Security security, TimeFrame timeFrame) {
        LinkedList<Candle> candles = security.getCandleMap().get(timeFrame);
        if(candles == null) {
            candles = new LinkedList<>();
            security.getCandleMap().put(timeFrame, candles);
        }
        Candle candle = new Candle();
        Candle previousCandle = null;
        if(!candles.isEmpty()) {
            candle.setCandleId(security.getCandleMap().get(timeFrame).getFirst().getCandleId() + 1);
            previousCandle = security.getCandleMap().get(timeFrame).getFirst();
        } else {
            candle.setCandleId(1L);
        }

        if(previousCandle != null && addTimeToDate(previousCandle.getDateOpen(), previousCandle.getTimeFrame()).isAfter(historicalCandleDTO.getHd().getTSEventParsed())) {
            // add to existing candle
            previousCandle.update(historicalCandleDTO);
        } else {
            candle.setTimeFrame(timeFrame);
            candle.setOpen(historicalCandleDTO.getOpen());
            candle.setHigh(historicalCandleDTO.getHigh());
            candle.setLow(historicalCandleDTO.getLow());
            candle.setClose(historicalCandleDTO.getClose());
            candle.setDateOpen(setFirstCandleDate(historicalCandleDTO.getHd().getTSEventParsed(), timeFrame));
            candle.setVolume(historicalCandleDTO.getVolume() + candle.getVolume());
            candle.setTicks(candle.getTicks() + 1);
            candles.push(candle);
            if(timeFrame != TimeFrame.ONE_MIN) {
                log.atInfo().log("Added Candle for " + security.getSymbol() + " on " + timeFrame + " at " + candle.getDateOpen());
            }
            if(timeFrame == TimeFrame.ONE_MIN) {
                trendLineAnalysisService.runTopDownAnalysis(security.getSymbol());
            }
        }

        ZonedDateTime startOfTradingDay = null;
        if(security.getCandleMap().containsKey(TimeFrame.ONE_MIN)) {
            startOfTradingDay = DateUtil.getMarketOpenDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(13).withMinute(30));
        }
        if(startOfTradingDay != null && !security.getStatisticsMap().containsKey(startOfTradingDay)) {
            SecurityStatistics securityStatistics = new SecurityStatistics();
            securityStatistics.setDateTime(startOfTradingDay);
            securityStatistics.setHigh(historicalCandleDTO.getHigh());
            securityStatistics.setLow(historicalCandleDTO.getLow());
            security.getStatisticsMap().put(startOfTradingDay, securityStatistics);
        }
    }

    protected ZonedDateTime setFirstCandleDate(ZonedDateTime zonedDateTime, TimeFrame timeFrame) {
        //determine the start time for 5 and 15 min candles regardless of the current ticks time
        Integer minuteDivisor = 5;
        if(timeFrame == TimeFrame.FIFTEEN_MIN) {
            minuteDivisor = 15;
        } else if(timeFrame == TimeFrame.FIVE_MIN) {
            minuteDivisor = 5;
        } else if(timeFrame == TimeFrame.ONE_MIN) {
            minuteDivisor = 1;
        }

        if(zonedDateTime.getMinute() % minuteDivisor == 0) {
            return zonedDateTime.truncatedTo(ChronoUnit.MINUTES);
        } else {
            Integer bucketCount = zonedDateTime.getMinute() / minuteDivisor;
            return zonedDateTime.withMinute(bucketCount * minuteDivisor).truncatedTo(ChronoUnit.MINUTES);
        }
    }

    protected ZonedDateTime addTimeToDate(ZonedDateTime dateTime, TimeFrame timeFrame) {
        if(timeFrame == TimeFrame.MONTHLY) {
            return dateTime.plusMonths(1);
        } else if(timeFrame == TimeFrame.WEEKLY) {
            return dateTime.plusWeeks(1);
        } else if(timeFrame == TimeFrame.DAILY) {
            return dateTime.plusDays(1);
        } else if(timeFrame == TimeFrame.FOUR_HOUR) {
            return dateTime.plusHours(4);
        } else if(timeFrame == TimeFrame.ONE_HOUR) {
            return dateTime.plusHours(1);
        } else if(timeFrame == TimeFrame.THIRTY_MIN) {
            return dateTime.plusMinutes(30);
        } else if(timeFrame == TimeFrame.FIFTEEN_MIN) {
            return dateTime.plusMinutes(15);
        } else if(timeFrame == TimeFrame.FIVE_MIN) {
            return dateTime.plusMinutes(5);
        } else if(timeFrame == TimeFrame.ONE_MIN) {
            return dateTime.plusMinutes(1);
        }
        return null;
    }

    protected ZonedDateTime determineTruncationUnit(TimeFrame timeFrame, ZonedDateTime dateTime) {
        if(timeFrame == TimeFrame.MONTHLY) {
            return dateTime.with(TemporalAdjusters.firstDayOfMonth()).truncatedTo(ChronoUnit.DAYS);
        } else if(timeFrame == TimeFrame.WEEKLY) {
            return dateTime.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)).truncatedTo(ChronoUnit.DAYS);
        } else {
            return dateTime.truncatedTo(ChronoUnit.DAYS);
        }
    }

}
