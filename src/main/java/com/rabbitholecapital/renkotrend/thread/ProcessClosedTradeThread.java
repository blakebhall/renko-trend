package com.rabbitholecapital.renkotrend.thread;

import com.rabbitholecapital.renkotrend.component.RabbitHoleSierraChartTradeBridge;
import com.rabbitholecapital.renkotrend.model.SierraTrade;
import com.rabbitholecapital.renkotrend.model.dto.CancelOrderDTO;
import com.rabbitholecapital.renkotrend.model.dto.OrderUpdateDTO;
import com.rabbitholecapital.renkotrend.model.dto.RabbitHoleTradeDTO;
import com.rabbitholecapital.renkotrend.socket.SocketConnection;

import java.util.Map;

public class ProcessClosedTradeThread extends Thread {

    private SocketConnection sierraChartSocketConnection;

    public ProcessClosedTradeThread(SocketConnection sierraChartSocketConnection) {
        this.sierraChartSocketConnection = sierraChartSocketConnection;
    }

    @Override
    public void run() {
        super.run();

        //TODO: loop through all pendingClosed Trades
        //TODO: check to see if they have already been processed and are being closed out
        //TODO: if they are fully closed move them to the closedTradeMap and be done with them

        while(true){

            synchronized (RabbitHoleSierraChartTradeBridge.TRADE_MANAGER){
                RabbitHoleTradeDTO rabbitHoleTradeDTOToRemove = null;
                for(Map.Entry<String, RabbitHoleTradeDTO> rabbitHoleTradeDTOEntry : RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingCloseRabbitHoleTradeDTOS().entrySet()) {

                    RabbitHoleTradeDTO rabbitHoleTradeDTO = rabbitHoleTradeDTOEntry.getValue();
                    if(rabbitHoleTradeDTO == null){
                        break;
                    }

                    //remove the trade from the active trade collection
                    if(RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getActiveRabbitHoleTradeDTOS().containsKey(rabbitHoleTradeDTO.getUuid())){
                        RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.removeActiveRabbitHoleTradeDTO(rabbitHoleTradeDTO);
                    }

                    if(RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getClosedRabbitHoleTradeDTOS().containsKey(rabbitHoleTradeDTO.getUuid())){
                        rabbitHoleTradeDTOToRemove = rabbitHoleTradeDTO;
                        break;
                    }

                    boolean noOpeningOrdersPending = true;
                    boolean noOpenStopLoss = true;
                    boolean noClosingOrdersPending = true;

                    for(int i = 0; i < rabbitHoleTradeDTO.getOpenTradeLegList().size(); i++){
                        //check to see if all the trade legs have been closed out
                        SierraTrade sierraTrade = null;
                        if(RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingTradeLegDTOList().containsKey(rabbitHoleTradeDTO.getOpenTradeLegList().get(i).getUuid())){
                            sierraTrade = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingTradeLegDTOList().get(rabbitHoleTradeDTO.getOpenTradeLegList().get(i).getUuid());
                            noOpeningOrdersPending = false;

                            //if we do find an open order lets fire off a cancel request to get it out of the way
                            if(sierraTrade.getTradeLeg().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__OPEN)){
                                if(sierraTrade.getTradeLeg().getServerOrderId() != null && !sierraTrade.getTradeLeg().getServerOrderId().equals("")){
                                    CancelOrderDTO cancelOrderDTO = new CancelOrderDTO();
                                    cancelOrderDTO.setClientOrderID(sierraTrade.getTradeLeg().getClientOrderId());
                                    cancelOrderDTO.setServerOrderID(sierraTrade.getTradeLeg().getServerOrderId());
                                    RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addMessagesToSendToSierraChart(cancelOrderDTO);
                                }
                            }

                        }else if(RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getFilledTradeLegDTOList().containsKey(rabbitHoleTradeDTO.getOpenTradeLegList().get(i).getUuid())){
                            sierraTrade = RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getFilledTradeLegDTOList().get(rabbitHoleTradeDTO.getOpenTradeLegList().get(i).getUuid());

                        }

                        /*
                        //check to see if all the stop loss orders have been cancelled
                        if(sierraTrade.getStopLoss().getOrderStatus().equals(OrderUpdateDTO.ORDER_STATUS__OPEN)){
                            // need to cancel any current OPEN stop loss orders
                            CancelOrderDTO cancelOrderDTO = new CancelOrderDTO();
                            cancelOrderDTO.setClientOrderID(sierraTrade.getStopLoss().getClientOrderId());
                            cancelOrderDTO.setServerOrderID(sierraTrade.getStopLoss().getServerOrderId());
                            RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addMessagesToSendToSierraChart(cancelOrderDTO);
                            noOpenStopLoss = false;
                        }
                         */

                    }

                    for(int i = 0; i < rabbitHoleTradeDTO.getCloseTradeLegList().size(); i++){
                        //check to see if all the trade legs have been closed out
                        if(RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.getPendingTradeLegDTOList().containsKey(rabbitHoleTradeDTO.getCloseTradeLegList().get(i).getUuid())){
                            noClosingOrdersPending = false;

                        }
                    }

                    if(!rabbitHoleTradeDTO.isCloseLegsCalculated()){
                        noClosingOrdersPending = false;
                    }

                    if(noOpeningOrdersPending && noOpenStopLoss && noClosingOrdersPending){
                        RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.addClosedRabbitHoleTradeDTO(rabbitHoleTradeDTO);
                        rabbitHoleTradeDTOToRemove = rabbitHoleTradeDTO;
                        RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.setCurrentTrade(null);
                    }


                }
                if(rabbitHoleTradeDTOToRemove != null){
                    RabbitHoleSierraChartTradeBridge.TRADE_MANAGER.removePendingCloseRabbitHoleTradeDTO(rabbitHoleTradeDTOToRemove);
                }

            }
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        }

    }
}
