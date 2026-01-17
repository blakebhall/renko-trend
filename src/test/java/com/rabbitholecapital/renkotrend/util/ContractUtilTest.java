package com.rabbitholecapital.renkotrend.util;

import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ContractUtilTest {

    @Test
    public void testGetContractByDate() {
        String expectedContractSymbol = "NQH5";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-03-14T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_rolldate() {
        String expectedContractSymbol = "NQM5";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-03-17T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_mid() {
        String expectedContractSymbol = "NQM5";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-04-17T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_end() {
        String expectedContractSymbol = "NQU5";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-06-17T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_endOfYear() {
        String expectedContractSymbol = "NQH6";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-12-22T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_lastMonthOfYear() {
        String expectedContractSymbol = "NQZ5";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-12-12T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_lastMonthOfYearNonRoll() {
        String expectedContractSymbol = "NQZ5";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-12-14T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

    @Test
    public void testGetContractByDate_lastMonthOfYearRoll() {
        String expectedContractSymbol = "NQH6";
        String baseSymbol = "NQ";
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("2025-12-15T00:00:00Z");
        String determinedSymbol = ContractUtil.getContractByDate(zonedDateTime, baseSymbol);
        assertEquals(expectedContractSymbol, determinedSymbol);
    }

}