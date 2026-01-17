package com.rabbitholecapital.renkotrend.util;

import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {

    @Test
    void getMarketOpenDate_Daylight() {
        ZonedDateTime expectedMarketOpenDate = ZonedDateTime.of(2025, 9, 5, 13, 30, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketOpenDateDST = ZonedDateTime.of(2025, 9, 5, 11, 30, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketOpenDate = DateUtil.getMarketOpenDate(marketOpenDateDST);
        assertEquals(expectedMarketOpenDate, marketOpenDate);
    }

    @Test
    void getMarketOpenDate_Standard() {
        ZonedDateTime expectedMarketOpenDate = ZonedDateTime.of(2025, 11, 5, 14, 30, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketOpenDateDST = ZonedDateTime.of(2025, 11, 5, 11, 30, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketOpenDate = DateUtil.getMarketOpenDate(marketOpenDateDST);
        assertEquals(expectedMarketOpenDate, marketOpenDate);
    }

    @Test
    void getMarketCloseDate_Daylight() {
        ZonedDateTime expectedMarketCloseDate = ZonedDateTime.of(2025, 9, 5, 19, 50, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketCloseDateDST = ZonedDateTime.of(2025, 9, 5, 18, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketCloseDate = DateUtil.getMarketCloseDate(marketCloseDateDST);
        assertEquals(expectedMarketCloseDate, marketCloseDate);
    }

    @Test
    void getMarketCloseDate_Standard() {
        ZonedDateTime expectedMarketCloseDate = ZonedDateTime.of(2025, 11, 5, 20, 50, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketCloseDateDST = ZonedDateTime.of(2025, 11, 5, 18, 0, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime marketCloseDate = DateUtil.getMarketCloseDate(marketCloseDateDST);
        assertEquals(expectedMarketCloseDate, marketCloseDate);
    }

}