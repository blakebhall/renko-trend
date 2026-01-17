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
public class TickMessage {

    @SerializedName("ts_recv")
    @Expose
    private Long tsReceived;

    @SerializedName("hd")
    @Expose
    private HD hd;

    @SerializedName("action")
    @Expose
    private String action;

    @SerializedName("side")
    @Expose
    private String side;

    @SerializedName("price")
    @Expose
    private Double price;

    @SerializedName("size")
    @Expose
    private Integer size;

    @SerializedName("channel_id")
    @Expose
    private Integer channelId;

    @SerializedName("order_id")
    @Expose
    private String orderId;

    @SerializedName("flags")
    @Expose
    private Integer flags;

    @SerializedName("ts_in_delta")
    @Expose
    private Integer tsInDelta;

    @SerializedName("sequence")
    @Expose
    private Integer sequence;

    @SerializedName("ts_out")
    @Expose
    private Long tsOut;

    public ZonedDateTime getDateReceived() {
        return DateUtil.parseEpocNanoDate(this.getTsReceived());
    }

    public Double parsePrice() {
        return this.getPrice() / 1_000_000_000;
    }

}
