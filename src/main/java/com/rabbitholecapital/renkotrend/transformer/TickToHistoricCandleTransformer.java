package com.rabbitholecapital.renkotrend.transformer;

import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import com.rabbitholecapital.renkotrend.model.message.TickMessage;

import static com.rabbitholecapital.renkotrend.component.MarketFeedManager.SECURITY_DEFINITION_MAP;

public class TickToHistoricCandleTransformer {

    private TickMessage tickMessage;

    public TickToHistoricCandleTransformer(TickMessage tickMessage) {
        this.tickMessage = tickMessage;
    }

    public HistoricalCandleDTO transform() {
        HistoricalCandleDTO historicalCandleDTO = new HistoricalCandleDTO();
        historicalCandleDTO.setSymbol(SECURITY_DEFINITION_MAP.get(tickMessage.getHd().getInstrumentId()).getSTypeInSymbol());
        historicalCandleDTO.setOpen(tickMessage.parsePrice());
        historicalCandleDTO.setHigh(tickMessage.parsePrice());
        historicalCandleDTO.setLow(tickMessage.parsePrice());
        historicalCandleDTO.setClose(tickMessage.parsePrice());
        historicalCandleDTO.setVolume(tickMessage.getSize());
        historicalCandleDTO.setHd(tickMessage.getHd());
        return historicalCandleDTO;
    }
}
