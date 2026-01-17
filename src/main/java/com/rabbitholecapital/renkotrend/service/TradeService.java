package com.rabbitholecapital.renkotrend.service;

import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.config.Parameters;
import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import com.rabbitholecapital.renkotrend.model.*;
import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import com.rabbitholecapital.renkotrend.model.dto.RabbitHoleTradeDTO;
import com.rabbitholecapital.renkotrend.transformer.TradeToRabbitHoleTradeDTOTransformer;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;

@Slf4j
@Service
public class TradeService {

    public void process(HistoricalCandleDTO historicalCandleDTO) {
        Security security = SecurityManager.getInstance().getSecurities().get(historicalCandleDTO.getSymbol());
        closeTrade(security);
        openLimitOrder(security);
        openTrade(security);
    }

    private void openTrade(Security security) {
        if (security.getTrade() != null && security.getTrade().getTradeStatus() == TradeStatus.PENDING_OPEN) {
            ZonedDateTime endOfTradingDay = DateUtil.getTradeCutoffDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(19).withMinute(50));
            if(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().isAfter(endOfTradingDay)) {
                log.atInfo().log("Trade Expired for " + security.getSymbol() + " at " + security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen());
                security.getTrade().setTradeStatus(TradeStatus.CANCELLED);
                security.getOldTrades().add(security.getTrade());
                security.setTrade(null);
                return;
            }

            Candle candle = security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst();
            if (security.getTrade().getTradeDirection() == TradeDirection.LONG) {
                //TODO: this needs to be refactored for test vs live mode
                if (candle.getClose() <= security.getTrade().getOpenPrice()) {
                    security.getTrade().setTradeStatus(TradeStatus.OPEN);
                    security.getTrade().setOpenDateTime(candle.getDateOpen());
                    log.atInfo().log("Trade Opened for " + security.getSymbol() + " at " + security.getTrade().getOpenPrice() + " Target: " + security.getTrade().getTargetPrice() + " Stop Loss: " + security.getTrade().getStopLossPrice() + " Trade Direction: " + security.getTrade().getTradeDirection());
                }
            } else if (security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
                if (candle.getClose() >= security.getTrade().getOpenPrice()) {
                    security.getTrade().setTradeStatus(TradeStatus.OPEN);
                    security.getTrade().setOpenDateTime(candle.getDateOpen());
                    log.atInfo().log("Trade Opened for " + security.getSymbol() + " at " + security.getTrade().getOpenPrice() + " Target: " + security.getTrade().getTargetPrice() + " Stop Loss: " + security.getTrade().getStopLossPrice() + " Trade Direction: " + security.getTrade().getTradeDirection());
                }
            }
            //send trades to SierraChart
            if(RabbitHoleSierraChartTradeBridge.SEND_TRADES_TO_SIERRA_CHART
                    && security.getTrade() != null
                    && security.getTrade().getTradeStatus() == TradeStatus.OPEN) {
                RabbitHoleTradeDTO rabbitHoleTradeDTO = new TradeToRabbitHoleTradeDTOTransformer().transform(security.getTrade());
                log.atInfo().log("Sending Trade to SierraChart: " + rabbitHoleTradeDTO.toString());
                RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addActiveRabbitHoleTradeDTO(rabbitHoleTradeDTO);
            }
        }
    }

    private void openLimitOrder(Security security) {
        if(security.getTrade() != null && security.getTrade().getTradeStatus() == TradeStatus.DETECTED) {

            if(security.getTrade().getTradeDirection() == TradeDirection.SHORT && !security.getTrade().isInverted()) {
                security.getTrade().setOpenPrice(security.getTrade().getCandleC().getHigh());
                security.getTrade().setStopLossPrice(security.getTrade().getEstimatedStopLossPrice() + (Parameters.STOP_LOSS_BUFFER_TICKS * Parameters.TICK_SIZE));
                Double stopLossDistance = security.getTrade().getStopLossPrice() - security.getTrade().getOpenPrice();
                Double takeProfitPrice = security.getTrade().getOpenPrice() - (stopLossDistance * Parameters.RISK_REWARD_RATIO);
                security.getTrade().setTargetPrice(takeProfitPrice);

            } else if(security.getTrade().getTradeDirection() == TradeDirection.LONG && !security.getTrade().isInverted()) {
                security.getTrade().setOpenPrice(security.getTrade().getCandleC().getLow());
                security.getTrade().setStopLossPrice(security.getTrade().getEstimatedStopLossPrice() - (Parameters.STOP_LOSS_BUFFER_TICKS * Parameters.TICK_SIZE));
                Double stopLossDistance = security.getTrade().getOpenPrice() - security.getTrade().getStopLossPrice();
                Double takeProfitPrice = security.getTrade().getOpenPrice() + (stopLossDistance * Parameters.RISK_REWARD_RATIO);
                security.getTrade().setTargetPrice(takeProfitPrice);
            }

            security.getTrade().setTradeStatus(TradeStatus.PENDING_OPEN);
            log.atInfo().log("Limit Order Opened for " + security.getSymbol() + " at " + security.getTrade().getOpenPrice() + " Target: " + security.getTrade().getTargetPrice() + " Stop Loss: " + security.getTrade().getStopLossPrice() + " Trade Direction: " + security.getTrade().getTradeDirection());

        }
    }

    private void closeTrade(Security security) {
        if(security.getTrade() != null && security.getTrade().getTradeStatus() == TradeStatus.OPEN) {
            ZonedDateTime endOfTradingDay = DateUtil.getMarketCloseDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(19).withMinute(50));
            Candle candle = security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst();
            RabbitHoleTradeDTO rabbitHoleTradeDTO = null;
            if(security.getTrade().getTradeDirection() == TradeDirection.LONG) {
                if(candle.getClose() >= security.getTrade().getTargetPrice()) {
                    security.getTrade().setTradeStatus(TradeStatus.CLOSED);
                    security.getTrade().setClosedPrice(security.getTrade().getTargetPrice());
                    security.getTrade().setClosedDateTime(candle.getDateOpen());
                    log.atInfo().log("Trade Closed for " + security.getSymbol() + " at " + candle.getClose() + " Target: " + security.getTrade().getTargetPrice()  + " Trade Direction: " + security.getTrade().getTradeDirection());
                    security.getOldTrades().add(security.getTrade());
                    rabbitHoleTradeDTO = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTO(security.getTrade().getUuid());
                    security.setTrade(null);
                } else if(candle.getClose() <= security.getTrade().getStopLossPrice()) {
                    security.getTrade().setTradeStatus(TradeStatus.CLOSED_STOP_LOSS);
                    security.getTrade().setClosedPrice(security.getTrade().getStopLossPrice());
                    security.getTrade().setClosedDateTime(candle.getDateOpen());
                    log.atInfo().log("Trade Stopped Out for " + security.getSymbol() + " at " + candle.getClose() + " Stop Loss: " + security.getTrade().getStopLossPrice()  + " Trade Direction: " + security.getTrade().getTradeDirection());
                    security.getOldTrades().add(security.getTrade());
                    rabbitHoleTradeDTO = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTO(security.getTrade().getUuid());
                    security.setTrade(null);
                }
            } else if(security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
                if(candle.getClose() <= security.getTrade().getTargetPrice()) {
                    security.getTrade().setTradeStatus(TradeStatus.CLOSED);
                    security.getTrade().setClosedPrice(security.getTrade().getTargetPrice());
                    security.getTrade().setClosedDateTime(candle.getDateOpen());
                    log.atInfo().log("Trade Closed for " + security.getSymbol() + " at " + candle.getClose() + " Target: " + security.getTrade().getTargetPrice()  + " Trade Direction: " + security.getTrade().getTradeDirection());
                    security.getOldTrades().add(security.getTrade());
                    rabbitHoleTradeDTO = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTO(security.getTrade().getUuid());
                    security.setTrade(null);
                } else if(candle.getClose() >= security.getTrade().getStopLossPrice()) {
                    security.getTrade().setTradeStatus(TradeStatus.CLOSED_STOP_LOSS);
                    security.getTrade().setClosedPrice(security.getTrade().getStopLossPrice());
                    security.getTrade().setClosedDateTime(candle.getDateOpen());
                    log.atInfo().log("Trade Stopped Out for " + security.getSymbol() + " at " + candle.getClose() + " Stop Loss: " + security.getTrade().getStopLossPrice()  + " Trade Direction: " + security.getTrade().getTradeDirection());
                    security.getOldTrades().add(security.getTrade());
                    rabbitHoleTradeDTO = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTO(security.getTrade().getUuid());
                    security.setTrade(null);
                }
            }
            if(security.getTrade() != null && security.getTrade().getTradeStatus() == TradeStatus.OPEN && candle.getDateOpen().isAfter(endOfTradingDay)) {
                log.atInfo().log("Trade Closed at End of Day for " + security.getSymbol() + " at " + candle.getClose());
                security.getTrade().setTradeStatus(TradeStatus.CLOSED_END_OF_DAY);
                security.getTrade().setClosedPrice(candle.getClose());
                security.getTrade().setClosedDateTime(candle.getDateOpen());
                security.getOldTrades().add(security.getTrade());
                rabbitHoleTradeDTO = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTO(security.getTrade().getUuid());
                security.setTrade(null);
            }

            //send trades to SierraChart
            if(RabbitHoleSierraChartTradeBridge.SEND_TRADES_TO_SIERRA_CHART && rabbitHoleTradeDTO != null) {
                rabbitHoleTradeDTO.setClosePrice(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getClose());
                log.atInfo().log("Sending Trade Closing to SierraChart: " + rabbitHoleTradeDTO.toString());
                RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addPendingCloseRabbitHoleTradeDTO(rabbitHoleTradeDTO);
            }
        }
    }
}
