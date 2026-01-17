package com.rabbitholecapital.renkotrend.model.dto;

import com.rabbitholecapital.renkotrend.model.Trade;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TradesDTO {

    private List<Trade> trades;

    public TradesDTO() {
        this.trades = new ArrayList<>();
    }
}
