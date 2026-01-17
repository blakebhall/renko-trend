package com.rabbitholecapital.renkotrend.service;

import com.rabbitholecapital.renkotrend.model.TimeFrame;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class MarketDataServiceTest {

    @Mock
    private final TrendLineAnalysisService trendLineAnalysisService;

    MarketDataServiceTest() {
        this.trendLineAnalysisService = mock(TrendLineAnalysisService.class);
    }

    @Test
    void setFirstCandleDate_fifteen_min() {
        ZonedDateTime firstCandleDate = ZonedDateTime.now().withHour(12).withMinute(21).withSecond(38).withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime expectedDate = ZonedDateTime.now().withHour(12).withMinute(15).withSecond(0).withZoneSameInstant(ZoneId.of("UTC")).truncatedTo(ChronoUnit.MINUTES);
        MarketDataService marketDataService = new MarketDataService(trendLineAnalysisService);
        ZonedDateTime responseDateTime = marketDataService.setFirstCandleDate(firstCandleDate, TimeFrame.FIFTEEN_MIN);
        assertEquals(expectedDate, responseDateTime);
    }

    @Test
    void setFirstCandleDate_fifteen_min_1() {
        ZonedDateTime firstCandleDate = ZonedDateTime.now().withHour(13).withMinute(14).withSecond(38).withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime expectedDate = ZonedDateTime.now().withHour(13).withMinute(0).withSecond(0).withZoneSameInstant(ZoneId.of("UTC")).truncatedTo(ChronoUnit.MINUTES);
        MarketDataService marketDataService = new MarketDataService(trendLineAnalysisService);
        ZonedDateTime responseDateTime = marketDataService.setFirstCandleDate(firstCandleDate, TimeFrame.FIFTEEN_MIN);
        assertEquals(expectedDate, responseDateTime);
    }

    @Test
    void setFirstCandleDate_fifteen_min_3() {
        ZonedDateTime firstCandleDate = ZonedDateTime.now().withHour(13).withMinute(30).withSecond(38).withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime expectedDate = ZonedDateTime.now().withHour(13).withMinute(30).withSecond(0).withZoneSameInstant(ZoneId.of("UTC")).truncatedTo(ChronoUnit.MINUTES);
        MarketDataService marketDataService = new MarketDataService(trendLineAnalysisService);
        ZonedDateTime responseDateTime = marketDataService.setFirstCandleDate(firstCandleDate, TimeFrame.FIFTEEN_MIN);
        assertEquals(expectedDate, responseDateTime);
    }

    @Test
    void setFirstCandleDate_fifteen_min_4() {
        ZonedDateTime firstCandleDate = ZonedDateTime.now().withHour(13).withMinute(45).withSecond(0).withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime expectedDate = ZonedDateTime.now().withHour(13).withMinute(45).withSecond(0).withZoneSameInstant(ZoneId.of("UTC")).truncatedTo(ChronoUnit.MINUTES);
        MarketDataService marketDataService = new MarketDataService(trendLineAnalysisService);
        ZonedDateTime responseDateTime = marketDataService.setFirstCandleDate(firstCandleDate, TimeFrame.FIFTEEN_MIN);
        assertEquals(expectedDate, responseDateTime);
    }

    @Test
    void setFirstCandleDate_five_min() {
        ZonedDateTime firstCandleDate = ZonedDateTime.now().withHour(12).withMinute(21).withSecond(38).withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime expectedDate = ZonedDateTime.now().withHour(12).withMinute(20).withSecond(0).withZoneSameInstant(ZoneId.of("UTC")).truncatedTo(ChronoUnit.MINUTES);
        MarketDataService marketDataService = new MarketDataService(trendLineAnalysisService);
        ZonedDateTime responseDateTime = marketDataService.setFirstCandleDate(firstCandleDate, TimeFrame.FIVE_MIN);
        assertEquals(expectedDate, responseDateTime);
    }

    @Test
    void setFirstCandleDate_one_min() {
        ZonedDateTime firstCandleDate = ZonedDateTime.now().withHour(12).withMinute(21).withSecond(38).withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime expectedDate = ZonedDateTime.now().withHour(12).withMinute(21).withSecond(0).withZoneSameInstant(ZoneId.of("UTC")).truncatedTo(ChronoUnit.MINUTES);
        MarketDataService marketDataService = new MarketDataService(trendLineAnalysisService);
        ZonedDateTime responseDateTime = marketDataService.setFirstCandleDate(firstCandleDate, TimeFrame.ONE_MIN);
        assertEquals(expectedDate, responseDateTime);
    }
}