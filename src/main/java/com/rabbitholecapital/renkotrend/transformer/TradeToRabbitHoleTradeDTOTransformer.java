package com.rabbitholecapital.renkotrend.transformer;

import com.rabbitholecapital.renkotrend.model.Trade;
import com.rabbitholecapital.renkotrend.model.dto.RabbitHoleTradeDTO;

public class TradeToRabbitHoleTradeDTOTransformer {

    public RabbitHoleTradeDTO transform(Trade trade) {
        RabbitHoleTradeDTO rabbitHoleTradeDTO = new RabbitHoleTradeDTO();
        rabbitHoleTradeDTO.setUuid(trade.getUuid());
        rabbitHoleTradeDTO.setTradingSymbol(trade.getTradingSymbol());
        rabbitHoleTradeDTO.setOpenPrice(trade.getOpenPrice());
        rabbitHoleTradeDTO.setStopLossPrice(trade.getStopLossPrice());
        rabbitHoleTradeDTO.setTakeProfitPrice(trade.getTargetPrice());
        rabbitHoleTradeDTO.setTradeDirection(trade.getTradeDirection());
        rabbitHoleTradeDTO.setStatus(trade.getTradeStatus().toString());

        return rabbitHoleTradeDTO;
    }
}
