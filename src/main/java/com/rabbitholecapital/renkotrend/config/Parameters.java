package com.rabbitholecapital.renkotrend.config;

import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Parameters {

    public static final ZonedDateTime DATA_START_DATE = ZonedDateTime.of(1989, 9, 1, 0,0,0,0, ZoneId.of("UTC"));

    public static final Double TICK_SIZE = 0.25;
    public static final Integer STOP_LOSS_BUFFER_TICKS = 2;
    public static final Double RISK_REWARD_RATIO = 2.0;

}
