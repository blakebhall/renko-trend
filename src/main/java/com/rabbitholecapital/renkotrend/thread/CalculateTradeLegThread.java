package com.rabbitholecapital.renkotrend.thread;


import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.model.SierraTrade;
import com.rabbitholecapital.renkotrend.model.TradeDirection;
import com.rabbitholecapital.renkotrend.model.TradeLeg;
import com.rabbitholecapital.renkotrend.model.dto.OrderUpdateDTO;
import com.rabbitholecapital.renkotrend.model.dto.RabbitHoleTradeDTO;
import com.rabbitholecapital.renkotrend.model.dto.SubmitNewSingleOrderDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.UUID;

@Slf4j
public class CalculateTradeLegThread extends Thread {

    public CalculateTradeLegThread() {
    }

    @Override
    public void run() {
        super.run();

        int tradeLegCount = RabbitHoleSierraChartTradeBridge.NUMBER_OF_CONTRACTS;
        String tradeAccount = RabbitHoleSierraChartTradeBridge.BROKERAGE_ACCOUNT_NUMBER;

        while (true){

            synchronized (RabbitHoleSierraChartTradeBridge.TRADE_MANAGER){

                for(Map.Entry<String, RabbitHoleTradeDTO> rabbitHoleTradeDTOEntry : RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTOS().entrySet()){

                    RabbitHoleTradeDTO rabbitHoleTradeDTO = rabbitHoleTradeDTOEntry.getValue();

                    if(rabbitHoleTradeDTO.isOpenLegsCalculated() == false && RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getCurrentTrade() == null){
                        for (int i = 0; i < tradeLegCount; i++) {


                            TradeLeg tradeLeg = new TradeLeg();
                            tradeLeg.setUuid(rabbitHoleTradeDTO.getUuid());
                            tradeLeg.setStopLossUuid(UUID.randomUUID().toString());
                            tradeLeg.setTakeProfitUuid(UUID.randomUUID().toString());
                            tradeLeg.setTradeDirection(rabbitHoleTradeDTO.getTradeDirection());
                            tradeLeg.setQuantity(1d);
                            tradeLeg.setTradingSymbol(rabbitHoleTradeDTO.getTradingSymbol());
                            tradeLeg.setTradeUuid(rabbitHoleTradeDTO.getUuid());

                            if(rabbitHoleTradeDTO.getTradeDirection().equals(TradeDirection.SHORT)) {
                                tradeLeg.setOpenPrice(rabbitHoleTradeDTO.getOpenPrice());

                            } else if (rabbitHoleTradeDTO.getTradeDirection().equals(TradeDirection.LONG)) {
                                tradeLeg.setOpenPrice(rabbitHoleTradeDTO.getOpenPrice());
                            }
                            tradeLeg.setStopLossPrice(rabbitHoleTradeDTO.getStopLossPrice());
                            tradeLeg.setTakeProfitPrice(rabbitHoleTradeDTO.getTakeProfitPrice());
                            rabbitHoleTradeDTO.getOpenTradeLegList().add(tradeLeg);


                            SierraTrade sierraTrade = new SierraTrade();
                            sierraTrade.setUuid(tradeLeg.getUuid());


                            //parent order
                            SubmitNewSingleOrderDTO tradeLegOrder = new SubmitNewSingleOrderDTO();
                            tradeLegOrder.setSymbol(tradeLeg.getTradingSymbol());
                            tradeLegOrder.setClientOrderId(tradeLeg.getUuid());
                            tradeLegOrder.setOrderType(SubmitNewSingleOrderDTO.ORDER_TYPE__MARKET);
                            if(tradeLeg.getTradeDirection().equals(TradeDirection.LONG)){
                                tradeLegOrder.setBuySell(SubmitNewSingleOrderDTO.BUY);
                            } else if (tradeLeg.getTradeDirection().equals(TradeDirection.SHORT)) {
                                tradeLegOrder.setBuySell(SubmitNewSingleOrderDTO.SELL);
                            }
                            tradeLegOrder.setPrice1(tradeLeg.getOpenPrice());
                            tradeLegOrder.setTimeInForce(SubmitNewSingleOrderDTO.TIME_IN_FORCE__GOOD_TILL_CANCELLED);
                            tradeLegOrder.setQuantity(tradeLeg.getQuantity());
                            tradeLegOrder.setTradeAccount(tradeAccount);
                            tradeLegOrder.setIsAutomatedOrder(1);
                            tradeLegOrder.setOpenOrClose(SubmitNewSingleOrderDTO.OPEN_CLOSE_TRADE__OPEN);
//                            tradeLegOrder.setIsParentOrder(1); //connects this order to the below order


                            /*
                            SubmitNewSingleOrderDTO stopLossOrder = new SubmitNewSingleOrderDTO();
                            stopLossOrder.setSymbol(tradeLeg.getTradingSymbol());
                            stopLossOrder.setClientOrderId(tradeLeg.getStopLossUuid());
                            stopLossOrder.setOrderType(SubmitNewSingleOrderDTO.ORDER_TYPE__STOP);
                            if(tradeLeg.getTradeDirection().equals(TradeDirection.LONG)){
                                stopLossOrder.setBuySell(SubmitNewSingleOrderDTO.SELL);
                            } else if (tradeLeg.getTradeDirection().equals(TradeDirection.SHORT)) {
                                stopLossOrder.setBuySell(SubmitNewSingleOrderDTO.BUY);
                            }
                            stopLossOrder.setPrice1(tradeLeg.getStopLossPrice());
                            stopLossOrder.setTimeInForce(SubmitNewSingleOrderDTO.TIME_IN_FORCE__GOOD_TILL_CANCELLED);
                            stopLossOrder.setQuantity(tradeLeg.getQuantity());
                            stopLossOrder.setTradeAccount(tradeAccount);
                            stopLossOrder.setIsAutomatedOrder(1);
                            stopLossOrder.setOpenOrClose(SubmitNewSingleOrderDTO.OPEN_CLOSE_TRADE__CLOSE);
                            */


/*
                            SubmitNewOCOOrderDTO submitNewOCOOrderDTO = new SubmitNewOCOOrderDTO();
                            submitNewOCOOrderDTO.setSymbol(tradeLeg.getTradingSymbol());
//                            submitNewOCOOrderDTO.setParentTriggerClientOrderID(tradeLeg.getUuid());


                            submitNewOCOOrderDTO.setClientOrderId_1(tradeLeg.getTakeProfitUuid());
                            submitNewOCOOrderDTO.setOrderType_1(SubmitNewOCOOrderDTO.ORDER_TYPE__MARKET_IF_TOUCHED);
                            if(tradeLeg.getTradeDirection().equals(TradeDirection.LONG)){
                                submitNewOCOOrderDTO.setBuySell_1(SubmitNewOCOOrderDTO.SELL);
                            }else{
                                submitNewOCOOrderDTO.setBuySell_1(SubmitNewOCOOrderDTO.BUY);
                            }
                            submitNewOCOOrderDTO.setPrice1_1(tradeLeg.getTakeProfitPrice());
                            submitNewOCOOrderDTO.setQuantity_1(tradeLeg.getQuantity());


                            submitNewOCOOrderDTO.setClientOrderId_2(tradeLeg.getStopLossUuid());
                            submitNewOCOOrderDTO.setOrderType_2(SubmitNewOCOOrderDTO.ORDER_TYPE__MARKET_IF_TOUCHED);
                            if(tradeLeg.getTradeDirection().equals(TradeDirection.LONG)){
                                submitNewOCOOrderDTO.setBuySell_2(SubmitNewOCOOrderDTO.SELL);
                            }else{
                                submitNewOCOOrderDTO.setBuySell_2(SubmitNewOCOOrderDTO.BUY);
                            }
                            submitNewOCOOrderDTO.setPrice1_2(tradeLeg.getStopLossPrice());
                            submitNewOCOOrderDTO.setQuantity_2(tradeLeg.getQuantity());


                            submitNewOCOOrderDTO.setTimeInForce(SubmitNewOCOOrderDTO.TIME_IN_FORCE__GOOD_TILL_CANCELLED);
                            submitNewOCOOrderDTO.setIsAutomatedOrder(1);
                            submitNewOCOOrderDTO.setTradeAccount(tradeAccount);
                            submitNewOCOOrderDTO.setOpenOrClose(SubmitNewOCOOrderDTO.OPEN_CLOSE_TRADE__CLOSE);
                            submitNewOCOOrderDTO.setPartialFillHandling(SubmitNewOCOOrderDTO.PARTIAL_FILL__HANDLING_REDUCE_QUANTITY);
*/

                            sierraTrade.setTradeLeg(tradeLegOrder);
//                            sierraTrade.setStopLoss(stopLossOrder);
//                            sierraTrade.setSubmitNewOCOOrderDTO(submitNewOCOOrderDTO);
                            RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addSierraTradeToPendingTradeLegDTOList(sierraTrade);
                            rabbitHoleTradeDTO.setOpenLegsCalculated(true);

                        }
                        RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.setCurrentTrade(rabbitHoleTradeDTO);

                    }

                }

                for(Map.Entry<String, RabbitHoleTradeDTO> rabbitHoleTradeDTOEntry : RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingCloseRabbitHoleTradeDTOS().entrySet()){

                    RabbitHoleTradeDTO rabbitHoleTradeDTO = rabbitHoleTradeDTOEntry.getValue();

                    if(rabbitHoleTradeDTO == null){
                        break;
                    }

                    if(rabbitHoleTradeDTO.isCloseLegsCalculated() == false){

                        int tradeLegFilledQuantity = 0;
                        for(int i = 0; i < rabbitHoleTradeDTO.getOpenTradeLegList().size(); i++){
                            SierraTrade sierraTrade = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getFilledTradeLegDTOList().get(rabbitHoleTradeDTO.getOpenTradeLegList().get(i).getUuid());
                            log.atInfo().log("Calculating TradeLeg: " + sierraTrade.getTradeLeg().getClientOrderId() + " Status: " + sierraTrade.getTradeLeg().getOrderStatus());
                            if(sierraTrade.getTradeLeg().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__FILLED)){
                                tradeLegFilledQuantity++;
                                log.atInfo().log("Adding Trade Leg Quantity to filled quantity");
                            }
                        }

                        //we are using the count of the filled contracts rather than the size of the collection
                        for (int i = 0; i < tradeLegFilledQuantity; i++) {

                            Double greedyAmount = 0d;

                            TradeLeg tradeLeg = new TradeLeg();
                            tradeLeg.setUuid(UUID.randomUUID().toString());
                            if(rabbitHoleTradeDTO.getTradeDirection().equals(TradeDirection.LONG)){
                                tradeLeg.setTradeDirection(TradeDirection.SHORT);
                            }else{
                                tradeLeg.setTradeDirection(TradeDirection.LONG);
                            }
                            tradeLeg.setQuantity(1d);
                            tradeLeg.setTradingSymbol(rabbitHoleTradeDTO.getTradingSymbol());
                            tradeLeg.setTradeUuid(rabbitHoleTradeDTO.getUuid());

                            if(rabbitHoleTradeDTO.getTradeDirection().equals(TradeDirection.SHORT)) {
                                tradeLeg.setOpenPrice(rabbitHoleTradeDTO.getClosePrice() + greedyAmount);

                            } else if (rabbitHoleTradeDTO.getTradeDirection().equals(TradeDirection.LONG)) {
                                tradeLeg.setOpenPrice(rabbitHoleTradeDTO.getClosePrice() - greedyAmount);
                            }
                            rabbitHoleTradeDTO.getCloseTradeLegList().add(tradeLeg);


                            SierraTrade sierraTrade = new SierraTrade();
                            sierraTrade.setUuid(tradeLeg.getUuid());

                            SubmitNewSingleOrderDTO submitNewSingleOrderDTO = new SubmitNewSingleOrderDTO();
                            submitNewSingleOrderDTO.setSymbol(tradeLeg.getTradingSymbol());
                            submitNewSingleOrderDTO.setClientOrderId(tradeLeg.getUuid());
                            submitNewSingleOrderDTO.setOrderType(SubmitNewSingleOrderDTO.ORDER_TYPE__MARKET);
                            if(tradeLeg.getTradeDirection().equals(TradeDirection.LONG)){
                                submitNewSingleOrderDTO.setBuySell(SubmitNewSingleOrderDTO.BUY);
                            } else if (tradeLeg.getTradeDirection().equals(TradeDirection.SHORT)) {
                                submitNewSingleOrderDTO.setBuySell(SubmitNewSingleOrderDTO.SELL);
                            }
                            submitNewSingleOrderDTO.setPrice1(tradeLeg.getClosePrice());
                            submitNewSingleOrderDTO.setTimeInForce(SubmitNewSingleOrderDTO.TIME_IN_FORCE__GOOD_TILL_CANCELLED);
                            submitNewSingleOrderDTO.setQuantity(tradeLeg.getQuantity());
                            submitNewSingleOrderDTO.setTradeAccount(tradeAccount);
                            submitNewSingleOrderDTO.setIsAutomatedOrder(1);
                            submitNewSingleOrderDTO.setOpenOrClose(SubmitNewSingleOrderDTO.OPEN_CLOSE_TRADE__CLOSE);

                            sierraTrade.setCloseTradeLeg(submitNewSingleOrderDTO);
                            RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addSierraTradeToPendingTradeLegDTOList(sierraTrade);
                            log.atInfo().log("Adding TradeLeg to SierraTrade Pending TradeLegList: " + sierraTrade.toString());
                            rabbitHoleTradeDTO.setCloseLegsCalculated(true);
                        }

                    }

                }

            }

        }

    }

}
