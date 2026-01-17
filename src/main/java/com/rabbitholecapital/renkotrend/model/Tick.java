package com.rabbitholecapital.renkotrend.model;

import com.google.gson.annotations.SerializedName;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class Tick {

    @SerializedName("ts_recv")
    private String tsRecv;
    @SerializedName("price")
    private Long price;
    @SerializedName("action")
    private String action;
    @SerializedName("side")
    private String side;
    @SerializedName("size")
    private Long size;
    @SerializedName("symbol")
    private String symbol;

    @Override
    public String toString() {
        return "Tick{" +
                "tsRecv='" + tsRecv + '\'' +
                ", zonedDateTime=" + getParsedDate().toString() +
                ", price=" + price +
                ", priceParsed=" + getPriceParsed().toString() +
                ", action='" + action + '\'' +
                ", side='" + side + '\'' +
                ", symbol='" + symbol + '\'' +
                ", parsedSymbol='" + getParsedSymbol() + '\'' +
                ", size=" + size +
                '}';
    }

    public Long getPriceParsed() {
        String price = this.price.toString();
        price = price.substring(0, price.length() - 8);
        return Long.valueOf(price);
    }

    public ZonedDateTime getParsedDate() {
        return DateUtil.parseDate(this.tsRecv);
    }

    public String getParsedSymbol() {
        return symbol.substring(0, symbol.length() - 2);
    }
}
