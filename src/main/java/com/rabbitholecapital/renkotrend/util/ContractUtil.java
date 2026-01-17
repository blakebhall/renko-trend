package com.rabbitholecapital.renkotrend.util;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;

public class ContractUtil {

    public static String getContractByDate(ZonedDateTime zonedDateTime, String baseContract) {
        int year = zonedDateTime.getYear();
        String yearString = Integer.toString(year).substring(3);

        if(zonedDateTime.getMonthValue() <= 3 && zonedDateTime.isBefore(zonedDateTime.withMonth(3).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.MONDAY)))) {
            return baseContract + "H" + yearString;
        } else if(zonedDateTime.getMonthValue() <= 6 && zonedDateTime.isBefore(zonedDateTime.withMonth(6).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.MONDAY)))) {
            return baseContract + "M" + yearString;
        } else if(zonedDateTime.getMonthValue() <= 9 && zonedDateTime.isBefore(zonedDateTime.withMonth(9).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.MONDAY)))) {
            return baseContract + "U" + yearString;
        } else if(zonedDateTime.getMonthValue() <= 12 && zonedDateTime.isBefore(zonedDateTime.withMonth(12).with(TemporalAdjusters.dayOfWeekInMonth(3, DayOfWeek.MONDAY)))) {
            return baseContract + "Z" + yearString;
        } else {
            year++;
            return baseContract + "H" + Integer.toString(year).substring(3);
        }
    }

}
