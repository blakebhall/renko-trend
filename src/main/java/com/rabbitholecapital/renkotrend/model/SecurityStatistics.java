package com.rabbitholecapital.renkotrend.model;

import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class SecurityStatistics {

    private ZonedDateTime dateTime;
    private Double high;
    private Double low;
    private Double fiveMinHigh;
    private Double fiveMinLow;
    private Double fifteenMinHigh;
    private Double fifteenMinLow;

    public SecurityStatistics() {
    }
}
