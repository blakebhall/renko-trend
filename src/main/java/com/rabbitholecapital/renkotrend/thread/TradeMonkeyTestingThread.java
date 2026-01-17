package com.rabbitholecapital.renkotrend.thread;

import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.config.Parameters;
import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import com.rabbitholecapital.renkotrend.model.*;
import com.rabbitholecapital.renkotrend.model.dto.RabbitHoleTradeDTO;
import com.rabbitholecapital.renkotrend.transformer.TradeToRabbitHoleTradeDTOTransformer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TradeMonkeyTestingThread extends Thread{



    @Override
    public void run() {
        super.run();
        log.info("TradeMonkeyTestingThread Started");

        Security security = null;

        boolean keepRunning = true;

        while(keepRunning) {
            try {
                Thread.sleep(10000);
                security = SecurityManager.getInstance().getSecurities().get("NQZ5");
                if(security.getCandleMap().get(TimeFrame.ONE_MIN).size() > 1) {
                    keepRunning = false;
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        Candle candle = security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst();


        log.atInfo().log("TradeMonkeyTesting: Creating Test Trade");
        Trade trade = new Trade();
        trade.setTradeStatus(TradeStatus.DETECTED);
        trade.setSymbol(security.getSymbol());
        trade.setDetectionDate(candle.getDateOpen());
        trade.setTradeDirection(TradeDirection.SHORT);
        security.setTrade(trade);
        log.atInfo().log("TradeMonkeyTesting: Test Trade Sent");


        if(security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
            security.getTrade().setOpenPrice(candle.getClose() - 10);
            security.getTrade().setStopLossPrice(candle.getClose() + 10);
            Double stopLossDistance = security.getTrade().getStopLossPrice() - security.getTrade().getOpenPrice();
            Double takeProfitPrice = security.getTrade().getOpenPrice() - (stopLossDistance * Parameters.RISK_REWARD_RATIO);
            security.getTrade().setTargetPrice(takeProfitPrice);

        } else if(security.getTrade().getTradeDirection() == TradeDirection.LONG) {
            security.getTrade().setOpenPrice(candle.getClose() + 10);
            security.getTrade().setStopLossPrice(candle.getClose() - 10);
            Double stopLossDistance = security.getTrade().getOpenPrice() - security.getTrade().getStopLossPrice();
            Double takeProfitPrice = security.getTrade().getOpenPrice() + (stopLossDistance * Parameters.RISK_REWARD_RATIO);
            security.getTrade().setTargetPrice(takeProfitPrice);
        }

        security.getTrade().setTradeStatus(TradeStatus.PENDING_OPEN);

        //send trades to SierraChart
        RabbitHoleTradeDTO rabbitHoleTradeDTO = new TradeToRabbitHoleTradeDTOTransformer().transform(security.getTrade());
        log.atInfo().log("Sending Trade to SierraChart: " + rabbitHoleTradeDTO.toString());
        RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addActiveRabbitHoleTradeDTO(rabbitHoleTradeDTO);

    }

}
