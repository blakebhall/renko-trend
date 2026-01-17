package com.rabbitholecapital.renkotrend.model.dto;

import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class HD {

    @SerializedName("ts_event")
    private String tsEvent;

    @SerializedName("rtype")
    private String rtype;

    @SerializedName("publisher_id")
    private String publisherId;

    @SerializedName("instrument_id")
    private Integer instrumentId;


    public ZonedDateTime getTSEventParsed() {
        String regex = "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{9}Z$";
        if(this.getTsEvent().matches(regex)) {
            return DateUtil.parseHistoricCandleDate(this.getTsEvent());
        } else {
            return DateUtil.parseEpocNanoDate(Long.valueOf(this.getTsEvent()));
        }

    }
}
