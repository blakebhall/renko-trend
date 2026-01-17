package com.rabbitholecapital.renkotrend.model.message;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.model.dto.HD;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
public class HeartbeatMessage {

    @SerializedName("hd")
    @Expose
    private HD hd;

    private String msg;

    @SerializedName("ts_out")
    @Expose
    private String tsOut;

    public ZonedDateTime getDateReceived() {
        return DateUtil.parseEpocNanoDate(Long.parseLong(this.getTsOut()));
    }
}
