package com.rabbitholecapital.renkotrend.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtil {

    public static ZonedDateTime parseHistoricCandleDate(String dateString) {
        return ZonedDateTime.parse(dateString);
    }

    public static ZonedDateTime parseSymbolDate(String dateString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(dateString, formatter);
        return localDate.atStartOfDay(ZoneOffset.UTC);
    }

    public static ZonedDateTime parseDate(String dateString) {
        Instant instant = Instant.parse(dateString);
        return instant.atZone(ZoneId.of("UTC"));
    }

    public static ZonedDateTime parseFileDate(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

        LocalDate date = LocalDate.parse(dateStr, formatter);

        return ZonedDateTime.of(date, LocalTime.MIDNIGHT, ZoneId.of("UTC"));
    }

    public static String fileDateFormat(ZonedDateTime dateTime) {
        DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return dateTime.format(customFormatter);
    }

    public static ZonedDateTime parseEpocNanoDate(Long dateTime) {
        return ZonedDateTime.ofInstant(Instant.ofEpochMilli(dateTime / 1_000_000), ZoneId.of("UTC"));
    }

    public static ZonedDateTime getMarketOpenDate(ZonedDateTime dateTime) {
        ZonedDateTime workingDateTime = dateTime.withZoneSameInstant(ZoneId.of("America/New_York"));
        workingDateTime = workingDateTime.withHour(9).withMinute(30).truncatedTo(ChronoUnit.MINUTES);
        return workingDateTime.withZoneSameInstant(ZoneId.of("UTC"));
    }

    public static ZonedDateTime getMarketCloseDate(ZonedDateTime dateTime) {
        ZonedDateTime workingDateTime = dateTime.withZoneSameInstant(ZoneId.of("America/New_York"));
        workingDateTime = workingDateTime.withHour(15).withMinute(50).truncatedTo(ChronoUnit.MINUTES);
        return workingDateTime.withZoneSameInstant(ZoneId.of("UTC"));
    }

    public static ZonedDateTime getTradeDetectionCutoffDate(ZonedDateTime dateTime) {
        ZonedDateTime workingDateTime = dateTime.withZoneSameInstant(ZoneId.of("America/New_York"));
        workingDateTime = workingDateTime.withHour(12).withMinute(0).truncatedTo(ChronoUnit.MINUTES);
        return workingDateTime.withZoneSameInstant(ZoneId.of("UTC"));
    }

    public static ZonedDateTime getTradeCutoffDate(ZonedDateTime dateTime) {
        ZonedDateTime workingDateTime = dateTime.withZoneSameInstant(ZoneId.of("America/New_York"));
        workingDateTime = workingDateTime.withHour(12).withMinute(30).truncatedTo(ChronoUnit.MINUTES);
        return workingDateTime.withZoneSameInstant(ZoneId.of("UTC"));
    }

}
